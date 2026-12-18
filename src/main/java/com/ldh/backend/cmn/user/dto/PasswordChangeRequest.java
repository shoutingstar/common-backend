package com.ldh.backend.cmn.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 마이페이지 비밀번호 변경 요청.
 *
 * 로그인한 본인이 바꾸는 것이므로 이메일 인증 대신 기존 비밀번호로 본인을 확인한다.
 * 자릿수·조합 규칙은 PasswordPolicy 가 서비스에서 검사한다.
 */
public record PasswordChangeRequest(
        @NotBlank(message = "기존 비밀번호는 필수입니다.")
        String currentPassword,

        @NotBlank(message = "새 비밀번호는 필수입니다.")
        String newPassword,

        @NotBlank(message = "새 비밀번호 확인은 필수입니다.")
        String newPasswordConfirm) {
}
