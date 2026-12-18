package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.NotBlank;

/** 로그인 요청. */
public record LoginRequest(
        @NotBlank(message = "로그인 ID 를 입력하세요.") String loginId,
        @NotBlank(message = "비밀번호를 입력하세요.") String password) {
}
