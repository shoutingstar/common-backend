package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 비밀번호 재설정 요청.
 *
 * 인증코드를 함께 받는 건, 화면이 "인증을 마쳤다"고 말하는 것을 믿지 않고
 * 서버에서 다시 확인하기 위해서다. 화면을 거치지 않고 이 API 만 때려도 막힌다.
 */
public record PasswordResetRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 200)
        String email,

        @NotBlank(message = "인증코드는 필수입니다.")
        @Size(max = 10)
        String code,

        @NotBlank(message = "비밀번호는 필수입니다.")
        String password,

        @NotBlank(message = "비밀번호 확인은 필수입니다.")
        String passwordConfirm) {
}
