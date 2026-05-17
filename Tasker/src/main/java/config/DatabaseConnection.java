package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static DatabaseConnection instance;

    private Connection connection;

    private final static String USER = System.getenv("DB_USER");
    private final static String PASSWORD = System.getenv("DB_PASSWORD");
    private final static String URL = "jdbc:postgresql://localhost:5432/TASKER";


    private DatabaseConnection(){
        try{
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            initSchema();
            System.out.println("Conexão com o banco de dados feita!");
        } catch (SQLException e){
            throw new RuntimeException("Erro: "+e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance(){
        if(instance == null){
            instance = new DatabaseConnection();
        }

        return instance;
    }

    public Connection getConnection(){
        return this.connection;
    }

    public void initSchema(){
        String sql = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "description TEXT, " +
                "done BOOLEAN DEFAULT FALSE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "tempoEstimado TIMESTAMP, " +
                "edited BOOLEAN DEFAULT FALSE, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ");";

        try(Statement stmt = this.connection.createStatement()){
            stmt.execute(sql);
        } catch (SQLException e){
            System.out.println("Erro: "+e.getMessage());
        }
    }
}
