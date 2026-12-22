package com.ldh.backend.cmn.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 관리자가 사용자 계정을 고치는 요청.
 * 직위와 부서는 null 로 보내면 미지정으로 되돌린다.
 */
public record UserAccountRequest(
        @NotBlank(message = "계정권한을 선택하세요.") String authCd,
        Long jbpsId,
        Long deptId,
        @NotBlank(message = "계정상태를 선택하세요.") String acntSttsCd) {
}
