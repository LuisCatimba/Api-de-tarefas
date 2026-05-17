package repository;

import model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {
    private Connection connection;

    public TaskRepository(Connection connection){
        this.connection = connection;
    }

    public Task save(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (id, title, description, done, created_at, tempoEstimado) VALUES(?, ?, ?, ?, ?, ?) RETURNING *";

        try(PreparedStatement ps = this.connection.prepareStatement(sql)){
            ps.setString(1, task.getId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getDescription());
            ps.setBoolean(4, task.getDone());
            ps.setTimestamp(5, Timestamp.valueOf(task.getCreated_at()));
            ps.setTimestamp(6, Timestamp.valueOf(task.getTempoEstimado()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return task;
    }

    public List<Task> findAll() throws SQLException{
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY created_at DESC";

        try (PreparedStatement ps = this.connection.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();


            while(rs.next()){
                tasks.add(mapRow(rs));
            }
        }
        return tasks;
    }

    public Task findTaskById(String id) throws SQLException {
        Task task = null;
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (PreparedStatement ps = this.connection.prepareStatement(sql)){
            ps.setString(1,id);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                task = mapRow(rs);
            }

            return task;
        }
    }

    public Task markAsDone(String id) throws SQLException {
        Task task = null;
        String sql = "UPDATE tasks SET done = TRUE WHERE id = ? RETURNING *;";

        try(PreparedStatement ps = this.connection.prepareStatement(sql)){
            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    task = mapRow(rs);
                }
            }
        }
        return task;
    }

    public Task update(String id, String title, String description) throws SQLException {
        Task task = null;
        String sql = "UPDATE tasks SET title = ?, description = ?, edited = true, updated_at = NOW() WHERE id = ? RETURNING *;";

        try (PreparedStatement ps = this.connection.prepareStatement(sql)){
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, id);

            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    task = mapRow(rs);
                }
            }
        }
        return task;
    }

    public Task delete (String id) throws SQLException{
        String sql = "DELETE FROM tasks WHERE id = ? RETURNING *";
        Task task = null;

        try(PreparedStatement ps = this.connection.prepareStatement(sql)){
            ps.setString(1, id);

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                task = mapRow(rs);
            }
        }
        return task;
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        return new Task(
                rs.getString("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getBoolean("done"),
                rs.getTimestamp("tempoEstimado").toLocalDateTime(),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getBoolean("edited"),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }

}
