package com.fructum.todo.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tasks")
public class TaskEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private boolean completed;

    protected TaskEntity() {}

    TaskEntity(String title) {
        this.title = title.strip();
    }

    void update(String title, Boolean completed) {
        if (title != null) {
            this.title = title.strip();
        }
        if (completed != null) {
            this.completed = completed;
        }
    }

    Task toTask() {
        return new Task(id, title, completed);
    }
}
