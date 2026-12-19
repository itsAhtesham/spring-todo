package com.fructum.todo.task;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatchTaskRequest(
        @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "must not be blank")
        @Size(max = 255) String title,
        Boolean completed) {

    @AssertTrue(message = "Provide a title or completed flag")
    public boolean isChangePresent() {
        return title != null || completed != null;
    }
}
