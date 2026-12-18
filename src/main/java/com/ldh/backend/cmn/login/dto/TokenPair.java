package com.ldh.backend.cmn.login.dto;

/**
 * 발급된 토큰 한 쌍. 컨트롤러가 httpOnly 쿠키로 내려보낸다.
 * 응답 본문에는 담지 않는다.
 */
public record TokenPair(String accessToken, String refreshToken) {
}
