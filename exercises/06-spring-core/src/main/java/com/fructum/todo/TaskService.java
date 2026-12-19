package com.fructum.todo;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final List<TaskOutput> outputs;

    public TaskService(List<TaskOutput> outputs) {
        this.outputs = outputs;
    }

    public void add(String title) {
        for (TaskOutput output : outputs) {
            if (!title.isBlank()) {
                output.write(title.strip().replaceAll("\\s+", " "));
            }
        }
    }
}
