package com.ldh.backend.cmn.login.dto;

import com.ldh.backend.cmn.user.dto.UserResponse;

/** 로그인·토큰 재발급 결과. 사용자 정보와 토큰을 함께 전달한다. */
public record LoginResult(UserResponse user, TokenPair tokens) {
}
