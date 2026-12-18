package com.ldh.backend.cmn.user.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.user.vo.UserVO;

/** 사용자 정보 응답. 비밀번호는 절대 담지 않는다. */
public record UserResponse(
        Long userId,
        String loginId,
        String userNm,
        String email,
        String authCd,
        OffsetDateTime lastLoginDt) {

    public static UserResponse from(UserVO user) {
        return new UserResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getUserNm(),
                user.getEmail(),
                user.getAuthCd(),
                user.getLastLoginDt());
    }
}
