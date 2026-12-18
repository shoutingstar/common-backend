package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 이메일 인증코드 발송 요청.
 *
 * purpose 는 화면이 정해서 보내지만, 그 값으로 권한이 생기지는 않는다.
 * 가입용은 아직 가입하지 않은 이메일이어야 하고 찾기·재설정은 그 반대라,
 * 목적을 바꿔 보내면 서버에서 막힌다.
 */
public record EmailSendRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 200)
        String email,

        @Pattern(regexp = "SIGNUP|FIND_ID|RESET_PW", message = "인증 목적이 올바르지 않습니다.")
        String purpose) {

    /** 목적을 안 보내면 회원가입으로 본다. */
    public String purposeOrDefault() {
        return (purpose == null || purpose.isBlank()) ? "SIGNUP" : purpose;
    }
}
