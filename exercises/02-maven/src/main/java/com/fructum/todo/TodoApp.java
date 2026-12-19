package com.fructum.todo;

public class TodoApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No task provided");
            return;
        }

        for (String arg: args){
            System.out.println("Task: " + arg);
        }
    }
}
