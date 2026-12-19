package com.fructum.todo;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final Map<String, TaskOutput> outputs;

    public TaskService(Map<String, TaskOutput> outputs) {
        this.outputs = outputs;
    }

    @PostConstruct
    void ready() {
        System.out.println("Ready: " + new TreeSet<>(outputs.keySet()));
    }

    public void add(String destination, String title) {
        TaskOutput output = outputs.get(destination);
        if (output == null) {
            System.out.println("Unknown output: " + destination);
            return;
        }
        if (!title.isBlank()) {
            output.write(title.strip().replaceAll("\\s+", " "));
        }
    }

    @PreDestroy
    void stop() {
        System.out.println("TaskService closed");
    }
}
