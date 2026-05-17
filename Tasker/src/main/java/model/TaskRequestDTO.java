package model;

import java.time.LocalDateTime;

public class TaskRequestDTO {
    private String title;
    private String description;
    private LocalDateTime tempoEstimado;

    public TaskRequestDTO(){}

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getTempoEstimado() {
        return this.tempoEstimado;
    }

    public void setTempoEstimado(LocalDateTime tempoEstimado) {
        this.tempoEstimado = tempoEstimado;
    }
}
