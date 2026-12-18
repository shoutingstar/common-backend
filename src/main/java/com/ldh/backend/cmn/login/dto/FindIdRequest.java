package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 아이디 찾기 요청. 인증코드를 서버에서 다시 확인한다. */
public record FindIdRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 200)
        String email,

        @NotBlank(message = "인증코드는 필수입니다.")
        @Size(max = 10)
        String code) {
}
