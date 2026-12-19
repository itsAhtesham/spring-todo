package com.fructum.todo;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class ContainerCheck {
    public static void main(String[] args) {
        try (var first = new AnnotationConfigApplicationContext(AppConfig.class);
             var second = new AnnotationConfigApplicationContext(AppConfig.class)) {
            TaskService service = first.getBean(TaskService.class);
            System.out.println("Same context: " + (service == first.getBean(TaskService.class)));
            System.out.println("Different contexts: " + (service == second.getBean(TaskService.class)));
            System.out.println("TaskOutput candidates: " +
                    String.join(", ", first.getBeanNamesForType(TaskOutput.class)));
            service.add("  Learn   Spring  ");
        }
    }
}
