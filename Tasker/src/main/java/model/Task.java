package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
    private String id;
    private String title;
    private String description;
    private boolean done;
    private LocalDateTime tempoEstimado;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
    private boolean edited;

    public Task(){}

    public Task(String id, String title, String description, boolean done, LocalDateTime tempoEstimado, LocalDateTime created_at, boolean edited, LocalDateTime updated_at) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.done = done;
        this.tempoEstimado = tempoEstimado;
        this.created_at = created_at;
        this.edited = edited;
        this.updated_at = updated_at;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public boolean getDone() {
        return this.done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public LocalDateTime getTempoEstimado() {
        return this.tempoEstimado;
    }

    public void setTempoEstimado(LocalDateTime tempoEstimado) {
        this.tempoEstimado = tempoEstimado;
    }

    public LocalDateTime getCreated_at(){
        return this.created_at;
    }

    public void setCreated_at(LocalDateTime created_at){
        this.created_at = created_at;
    }

    public boolean isEdited() {
        return edited;
    }

    public void setEdited(boolean edited) {
        this.edited = edited;
    }

    public boolean isDone() {
        return done;
    }

    public LocalDateTime getUpdated_at() {
        return this.updated_at;
    }

    public void setUpdated_at(LocalDateTime updated_at) {
        this.updated_at = updated_at;
    }
}
