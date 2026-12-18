package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 이메일 인증코드 확인 요청. purpose 설명은 EmailSendRequest 참고. */
public record EmailVerifyRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 200)
        String email,

        @NotBlank(message = "인증코드는 필수입니다.")
        @Size(max = 10)
        String code,

        @Pattern(regexp = "SIGNUP|FIND_ID|RESET_PW", message = "인증 목적이 올바르지 않습니다.")
        String purpose) {

    /** 목적을 안 보내면 회원가입으로 본다. */
    public String purposeOrDefault() {
        return (purpose == null || purpose.isBlank()) ? "SIGNUP" : purpose;
    }
}
