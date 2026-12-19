package com.fructum.todo;
import org.apache.commons.lang3.StringUtils;



public class TodoApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No task provided");
            return;
        }

        for (String arg: args){
            if (StringUtils.isBlank(arg)) {
                continue;
            }
            System.out.println("Task: " + StringUtils.normalizeSpace(arg));
        }
    }
}
