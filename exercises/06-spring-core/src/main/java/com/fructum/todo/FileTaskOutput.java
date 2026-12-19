package com.fructum.todo;

import org.springframework.stereotype.Component;

@Component
public class FileTaskOutput implements TaskOutput {

    @Override
    public void write(String title) {
        System.out.println("Writing to file: " + title);
    }
}