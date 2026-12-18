package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 회원가입 요청. */
public record SignupRequest(
        @NotBlank(message = "로그인 ID 는 필수입니다.") @Size(min = 4, max = 50) String loginId,
        @NotBlank(message = "사용자명은 필수입니다.") @Size(max = 100) String userNm,
        @NotBlank(message = "비밀번호는 필수입니다.") @Size(min = 8, max = 60) String password,
        @Email(message = "이메일 형식이 올바르지 않습니다.") @Size(max = 200) String email) {
}
