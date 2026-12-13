package com.ldh.backend.todo.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.todo.service.TodoVO;

public record TodoResponse(Long id, String title, boolean done, OffsetDateTime createdAt) {

    public static TodoResponse from(TodoVO todo) {
        return new TodoResponse(todo.getId(), todo.getTitle(), todo.isDone(), todo.getCreatedAt());
    }
}
