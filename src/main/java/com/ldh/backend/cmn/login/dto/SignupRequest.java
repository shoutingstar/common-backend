package com.ldh.backend.cmn.login.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 회원가입 요청.
 *
 * 비밀번호 자릿수·조합 규칙은 길이만으로 판단할 수 없어 여기서 재지 않는다.
 * PasswordPolicy 가 서비스에서 검사한다.
 */
public record SignupRequest(
        @NotBlank(message = "아이디는 필수입니다.")
        @Size(min = 4, max = 50, message = "아이디는 4~50자여야 합니다.")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "아이디는 영문·숫자·밑줄만 쓸 수 있습니다.")
        String loginId,

        @NotBlank(message = "이름은 필수입니다.")
        @Size(max = 100)
        String userNm,

        @NotBlank(message = "비밀번호는 필수입니다.")
        String password,

        @NotBlank(message = "비밀번호 확인은 필수입니다.")
        String passwordConfirm,

        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 200)
        String email,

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
        String addrDetail,

        /** 필수정보 수집·이용 동의. */
        @AssertTrue(message = "필수정보 수집·이용에 동의해야 가입할 수 있습니다.")
        boolean agree,

        /** 소속 부서. 고르지 않으면 null */
        Long deptId,

        @NotBlank(message = "담당 업무는 필수입니다.")
        @Size(max = 200, message = "담당 업무는 200자까지 입력할 수 있습니다.")
        String chrgWork,

        /** 신청하는 계정권한. 관리자가 승인해야 붙는다. */
        @NotBlank(message = "신청할 계정권한을 선택하세요.")
        String aplyAuthCd,

        /** 신청하는 업무권한. 고르지 않으면 null */
        Long aplyWorkAuthId) {
}
