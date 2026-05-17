package service;

import exceptions.EntidadeNaoEncontradaException;
import model.Task;
import repository.TaskRepository;
import utils.IdGenerator;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class TaskService {
    private final TaskRepository taskRepository;
    final boolean DONE = false;
    final boolean EDITED = false;

    public TaskService(TaskRepository taskRepository){
        this.taskRepository = taskRepository;
    }

    public Task save(String title, String description, LocalDateTime tempoEstimado)
    throws IllegalArgumentException, SQLException {
        if (title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("O título não pode estar vazio.");
        }

        if (description == null || description.trim().isEmpty()){
            throw new IllegalArgumentException("Descrição não pode estar vazio");
        }

        if(tempoEstimado.isBefore(LocalDateTime.now())){
            throw new IllegalArgumentException("A tempo estimado não pode ser antes de hoje");
        }

        Task task = new Task(IdGenerator.execute(), title, description, DONE, tempoEstimado, LocalDateTime.now(), EDITED, LocalDateTime.now());

        return taskRepository.save(task);
    }

    public List<Task> findAll() throws SQLException{
        return this.taskRepository.findAll();
    }

    public Task findById(String id) throws EntidadeNaoEncontradaException, SQLException {
        Task task = this.taskRepository.findTaskById(id);

        if (task == null){
            throw new EntidadeNaoEncontradaException("Tarefa com id "+id+" não encontrada");
        }

        return task;
    }

    public Task update(String id, String title, String description)
            throws IllegalArgumentException, EntidadeNaoEncontradaException, SQLException{
        if (title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("O título não pode estar vazio.");
        }

        if (description == null || description.trim().isEmpty()){
            throw new IllegalArgumentException("Descrição não pode estar vazio");
        }

        Task task = this.taskRepository.findTaskById(id);

        if(task == null){
            throw new EntidadeNaoEncontradaException("Tarefa com "+id+" não encontrada");
        }

        return this.taskRepository.update(id,title, description);
    }

    public Task markAsDone(String id) throws EntidadeNaoEncontradaException, SQLException{
        Task task = this.taskRepository.findTaskById(id);

        if (task == null){
            throw new EntidadeNaoEncontradaException("Tarefa com "+id+" não encontrada");
        }

        return this.taskRepository.markAsDone(id);
    }

    public Task delete(String id) throws EntidadeNaoEncontradaException, SQLException{
        Task task = this.taskRepository.findTaskById(id);

        if (task == null){
            throw new EntidadeNaoEncontradaException("Tarefa com id "+id+" não encontrada");
        }

        return this.taskRepository.delete(id);
    }
}
