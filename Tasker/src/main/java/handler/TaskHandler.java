package handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import exceptions.EntidadeNaoEncontradaException;
import model.Task;
import model.TaskRequestDTO;
import model.TaskResponseDTO;
import model.TaskUpdateDTO;
import service.TaskService;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class TaskHandler implements HttpHandler {
    private final TaskService taskService;
    private final ObjectMapper MAPPER;

    public TaskHandler(TaskService taskService) {
        this.taskService = taskService;
        this.MAPPER = new ObjectMapper();
        this.MAPPER.registerModule(new JavaTimeModule());
        this.MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        String method = exchange.getRequestMethod().toUpperCase();
        int statusCode = 200;

        String[] segmentsURL = exchange.getRequestURI().getPath().split("/");

        try{
            switch (method) {
                case "POST" -> handlePost(exchange);
                case "GET" -> handleGet(exchange, segmentsURL);
                case "PUT" -> handlePut(exchange, segmentsURL);
                case "PATCH" -> handlePatch(exchange, segmentsURL);
                case "DELETE" -> handleDelete(exchange, segmentsURL);
                default -> sendResponse(exchange, 405, new TaskResponseDTO<Task>(statusCode, "Método não permitido", null));
            }
        } catch (IOException e){
            sendResponse(exchange, 500, new TaskResponseDTO<Task>(statusCode, "Erro interno no servidor", null));
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException{
        TaskRequestDTO taskRequestDTO = MAPPER.readValue(exchange.getRequestBody(), TaskRequestDTO.class);
        int statusCode = 201;

        String title = taskRequestDTO.getTitle();
        String description = taskRequestDTO.getDescription();
        LocalDateTime tempoEstimado = taskRequestDTO.getTempoEstimado();

        try{
            Task task = this.taskService.save(title, description, tempoEstimado);
            sendResponse(exchange, statusCode,  new TaskResponseDTO<Task>(statusCode, "Tarefa criada com sucesso", task));

        } catch(IllegalArgumentException e){
            statusCode = 400;
            sendResponse(exchange, statusCode,  new TaskResponseDTO<Task>(statusCode, e.getMessage(), null));
        } catch (SQLException e){
            statusCode = 500;
            sendResponse(exchange, statusCode,  new TaskResponseDTO<Task>(statusCode, "Erro ao salvar no banco", null));
            System.out.println(e.getMessage());
        }
    }

    private void handleGet(HttpExchange exchange, String[] segmentsURL) throws IOException{
        int statusCode = 200;
        if (segmentsURL.length == 2){
            try{
                List<Task> tasks = this.taskService.findAll();
                sendResponse(exchange, statusCode, new TaskResponseDTO<List<Task>>(statusCode, "Tarefas listadas", tasks));
            } catch (Exception e){
                statusCode = 500;
                sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Erro ao buscar tarefas", null));
            }
        } else if (segmentsURL.length <= 3){
            String id = segmentsURL[2];
            try{
                Task task = this.taskService.findById(id);
                sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Tarefa encontrada com sucesso", task));

            } catch (SQLException e){
                statusCode = 500;
                sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Erro ao buscar tarefa no banco", null));
            } catch (EntidadeNaoEncontradaException e){
                statusCode = 404;
                sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, e.getMessage(), null));
            }
        }
    }

    private void handlePut(HttpExchange exchange, String[] segmentsURL) throws IOException {
        String id = segmentsURL[2];
        TaskUpdateDTO taskUpdateDTO = MAPPER.readValue(exchange.getRequestBody(), TaskUpdateDTO.class);
        int statusCode = 200;

        String title = taskUpdateDTO.getTitle();
        String description = taskUpdateDTO.getDescription();

        try{
            Task task = this.taskService.update(id, title,description);
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Tarefa actualizada com sucesso", task));
        } catch(SQLException e){
            statusCode = 500;
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Erro ao actualizar a tarefa", null));
            System.out.println(e.getMessage());
        } catch (EntidadeNaoEncontradaException e){
            statusCode = 404;
            sendResponse(exchange, statusCode, null);
        }
    }

    private void handlePatch(HttpExchange exchange, String[] segmentsURL) throws IOException {
        String id = segmentsURL[2];
        int statusCode = 200;

        try {
            Task task = this.taskService.markAsDone(id);
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Tarefa marcada como feita", task));
        } catch (SQLException e){
            statusCode = 500;
            sendResponse(exchange, statusCode, null);
            System.out.println("Erro: "+e.getMessage());
        } catch (EntidadeNaoEncontradaException e){
            statusCode = 404;
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, e.getMessage(), null));
        }
    }

    private void handleDelete(HttpExchange exchange, String[] segmentsURL) throws IOException{
        String id = segmentsURL[2];
        int statusCode = 200;

        try{
            Task task = this.taskService.delete(id);
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Tarefa eliminada com sucesso", task));
        } catch(SQLException e){
            statusCode = 500;
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, "Erro ao eliminar tarefa", null));
        }   catch (EntidadeNaoEncontradaException e){
            statusCode = 404;
            sendResponse(exchange, statusCode, new TaskResponseDTO<Task>(statusCode, e.getMessage(), null));
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, Object body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        String jsonResponse = MAPPER.writeValueAsString(body);

        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
