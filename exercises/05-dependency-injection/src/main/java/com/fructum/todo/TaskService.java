package com.fructum.todo;

public class TaskService {
    private final TaskOutput output;

    public TaskService(TaskOutput output) {
        this.output = output;
    }

    public void add(String title) {
        if (!title.isBlank()) {
            output.write(title.strip().replaceAll("\\s+", " "));
        }
    }
}
