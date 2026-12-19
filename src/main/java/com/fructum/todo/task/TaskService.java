package com.fructum.todo.task;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository tasks;

    public TaskService(TaskRepository tasks) {
        this.tasks = tasks;
    }

    @Transactional
    public Task create(String title) {
        return tasks.save(new TaskEntity(title)).toTask();
    }

    public List<Task> getAllTasks() {
        return tasks.findAllByOrderByIdAsc().stream().map(TaskEntity::toTask).toList();
    }

    public Task findById(long id) {
        return tasks.findById(id).orElseThrow(() -> new TaskNotFoundException(id)).toTask();
    }

    @Transactional
    public Task update(long id, String title, Boolean completed) {
        TaskEntity task = requireForUpdate(id);
        task.update(title, completed);
        return task.toTask();
    }

    @Transactional
    public void delete(long id) {
        tasks.delete(requireForUpdate(id));
    }

    private TaskEntity requireForUpdate(long id) {
        return tasks.findForUpdate(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
}
