package com.ldh.backend.cmn.util;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * 인증 토큰을 담는 httpOnly 쿠키를 만든다.
 * 자바스크립트에서 읽지 못하게 해서 XSS 로 토큰이 새는 것을 막는다.
 */
@Component
public class CookieUtil {

    public static final String ACCESS_TOKEN_COOKIE = "accessToken";
    public static final String REFRESH_TOKEN_COOKIE = "refreshToken";

    private final boolean secure;
    private final String sameSite;

    public CookieUtil(
            @Value("${app.auth.cookie-secure:false}") boolean secure,
            @Value("${app.auth.cookie-same-site:Lax}") String sameSite) {
        this.secure = secure;
        this.sameSite = sameSite;
    }

    public ResponseCookie accessTokenCookie(String token, Duration maxAge) {
        return build(ACCESS_TOKEN_COOKIE, token, maxAge);
    }

    public ResponseCookie refreshTokenCookie(String token, Duration maxAge) {
        return build(REFRESH_TOKEN_COOKIE, token, maxAge);
    }

    /** 로그아웃 시 쿠키를 즉시 만료시킨다. */
    public ResponseCookie expired(String name) {
        return build(name, "", Duration.ZERO);
    }

    private ResponseCookie build(String name, String value, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
