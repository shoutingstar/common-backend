package com.ldh.backend.cmn.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 마이페이지 내 정보 수정 요청.
 *
 * 검증 규칙은 회원가입(SignupRequest)과 같게 맞춘다. 가입 때는 되고
 * 수정 때는 안 되는 값이 생기지 않게 하려는 것이다.
 * 아이디·이메일·권한은 여기서 바꿀 수 없다.
 */
public record ProfileUpdateRequest(
        @NotBlank(message = "이름은 필수입니다.")
        @Size(max = 100)
        String userNm,

        @NotBlank(message = "휴대전화번호는 필수입니다.")
        @Pattern(regexp = "^01[016789]-?\\d{3,4}-?\\d{4}$", message = "휴대전화번호 형식이 올바르지 않습니다.")
        String mobileNo,

        /** 집전화는 선택 입력이다. */
        @Pattern(regexp = "^$|^0\\d{1,2}-?\\d{3,4}-?\\d{4}$", message = "집전화번호 형식이 올바르지 않습니다.")
        String telNo,

        @NotBlank(message = "우편번호는 필수입니다.")
        @Size(max = 10)
        String zipCd,

        @NotBlank(message = "주소는 필수입니다.")
        @Size(max = 300)
        String addr,

        @NotBlank(message = "상세주소는 필수입니다.")
        @Size(max = 300)
        String addrDetail) {
}
