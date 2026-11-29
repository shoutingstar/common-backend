package com.ldh.backend.todo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TodoRequest(
        @NotBlank(message = "title 은 필수입니다.") @Size(max = 200) String title,
        Boolean done) {
}
