package com.fructum.todo;

import java.util.ArrayList;
import java.util.List;

public class InjectionCheck {
    private static class RecordingOutput implements TaskOutput {
        final List<String> titles = new ArrayList<>();

        @Override
        public void write(String title) {
            titles.add(title);
        }
    }

    public static void main(String[] args) {
        RecordingOutput first = new RecordingOutput();
        RecordingOutput second = new RecordingOutput();
        TaskService service = new TaskService(first);
        TaskService other = new TaskService(second);

        service.add("  Learn   Spring ");
        service.add("   ");
        other.add("Build APIs");
        service.add("Write tests");

        if (!first.titles.equals(List.of("Learn Spring", "Write tests"))
                || !second.titles.equals(List.of("Build APIs"))) {
            throw new AssertionError("Each service should write to its own output.");
        }
        System.out.println("Constructor injection verified");
    }
}
