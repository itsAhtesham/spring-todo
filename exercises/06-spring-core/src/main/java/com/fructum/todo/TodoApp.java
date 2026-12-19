package com.fructum.todo;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TodoApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No task provided");
            return;
        }

        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            TaskService service = context.getBean(TaskService.class);

            TaskService service1 = context.getBean(TaskService.class);
            TaskService service2 = context.getBean(TaskService.class);

            System.out.println(service1 == service2);

            for (String title : args) {
                service.add(title);
            }
        }
    }
}
