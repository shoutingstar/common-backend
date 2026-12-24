package com.ldh.backend.cmn.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 관리자가 사용자 계정을 고치는 요청.
 * 직위·부서·업무권한은 null 로 보내면 미지정으로 되돌린다.
 */
public record UserAccountRequest(
        @NotBlank(message = "계정권한을 선택하세요.") String authCd,
        Long jbpsId,
        Long deptId,
        @NotBlank(message = "계정상태를 선택하세요.") String acntSttsCd,
        Long workAuthId,

        @Size(max = 200, message = "담당 업무는 200자까지 입력할 수 있습니다.")
        String chrgWork,

        /** 계정권한이나 업무권한이 바뀔 때는 반드시 있어야 한다. 권한변경이력에 남는다. */
        @Size(max = 200, message = "처리 사유는 200자까지 입력할 수 있습니다.")
        String prcsRsn) {
}
