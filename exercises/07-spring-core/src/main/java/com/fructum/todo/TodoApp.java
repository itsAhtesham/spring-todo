package com.fructum.todo;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TodoApp {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: bash run.sh <console|file> \"task title\"");
            return;
        }
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            TaskService service = context.getBean(TaskService.class);
            TaskDraft draft = context.getBean(TaskDraft.class);
            System.out.println("Same service: " + (service == context.getBean(TaskService.class)));
            System.out.println("Same draft: " + (draft == context.getBean(TaskDraft.class)));
            service.add(args[0], args[1]);
        }
    }
}
