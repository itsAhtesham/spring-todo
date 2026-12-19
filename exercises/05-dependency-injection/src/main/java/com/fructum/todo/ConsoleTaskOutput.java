package com.fructum.todo;

public class ConsoleTaskOutput implements TaskOutput {
    @Override
    public void write(String title) {
        System.out.println("Task: " + title);
    }
}
