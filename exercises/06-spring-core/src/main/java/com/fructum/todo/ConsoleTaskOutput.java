package com.fructum.todo;
import org.springframework.stereotype.Component;

@Component
public class ConsoleTaskOutput implements TaskOutput {
    @Override
    public void write(String title) {
        System.out.println("Task: " + title);
    }
}
