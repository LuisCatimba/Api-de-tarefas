package App;

import com.sun.net.httpserver.HttpServer;
import config.DatabaseConnection;
import handler.TaskHandler;
import repository.TaskRepository;
import service.TaskService;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        final int PORTA = 8080;
        Connection connection = DatabaseConnection.getInstance().getConnection();

        TaskRepository taskRepository = new TaskRepository(connection);
        TaskService taskService = new TaskService(taskRepository);


        try{
            HttpServer server = HttpServer.create(new InetSocketAddress(PORTA), 0);
            server.setExecutor(Executors.newCachedThreadPool());

            server.createContext("/task", new TaskHandler(taskService));

            server.start();
        } catch(IOException e){
            System.out.println("Erro: "+e.getMessage());
        }
    }
}
