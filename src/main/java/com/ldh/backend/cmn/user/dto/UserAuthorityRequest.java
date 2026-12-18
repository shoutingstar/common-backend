package com.ldh.backend.cmn.user.dto;

import jakarta.validation.constraints.NotBlank;

/** 사용자에게 권한을 부여하는 요청. */
public record UserAuthorityRequest(
        @NotBlank(message = "권한 코드를 선택하세요.") String authCd) {
}
