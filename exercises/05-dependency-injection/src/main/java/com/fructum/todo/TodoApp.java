package com.fructum.todo;

public class TodoApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No task provided");
            return;
        }

        TaskOutput op = new ConsoleTaskOutput();
        TaskService service = new TaskService(op);
        for (String arg : args) {
            service.add(arg);
        }
    }
}
