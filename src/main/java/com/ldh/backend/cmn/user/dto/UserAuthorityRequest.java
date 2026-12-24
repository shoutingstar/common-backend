package com.ldh.backend.cmn.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 사용자에게 권한을 부여하는 요청. */
public record UserAuthorityRequest(
        @NotBlank(message = "권한 코드를 선택하세요.") String authCd,

        /** 권한이 실제로 바뀔 때는 반드시 있어야 한다. 권한변경이력에 남는다. */
        @Size(max = 200, message = "처리 사유는 200자까지 입력할 수 있습니다.")
        String prcsRsn) {
}
