package com.ldh.backend.todo.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.todo.Todo;

public record TodoResponse(Long id, String title, boolean done, OffsetDateTime createdAt) {

    public static TodoResponse from(Todo todo) {
        return new TodoResponse(todo.getId(), todo.getTitle(), todo.isDone(), todo.getCreatedAt());
    }
}
