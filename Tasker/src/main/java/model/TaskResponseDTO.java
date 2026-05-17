package model;

public class TaskResponseDTO<T> {
    private int statusCode;
    private String message;
    private T date;

    public TaskResponseDTO(int statusCode, String message, T date) {
        this.statusCode = statusCode;
        this.message = message;
        this.date = date;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }

    public T getDate() {
        return date;
    }
}
