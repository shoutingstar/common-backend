package com.ldh.backend.cmn.controller;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.dto.LoginRequest;
import com.ldh.backend.cmn.dto.LoginResult;
import com.ldh.backend.cmn.dto.SignupRequest;
import com.ldh.backend.cmn.dto.UserResponse;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.service.EgovLoginService;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.validation.Valid;

/**
 * 인증 API.
 * 토큰은 응답 본문이 아니라 httpOnly 쿠키로 내려보낸다.
 */
@RestController
@RequestMapping("/api/auth")
public class EgovLoginController {

    private final EgovLoginService loginService;
    private final CookieUtil cookieUtil;
    private final JwtProvider jwtProvider;

    public EgovLoginController(EgovLoginService loginService, CookieUtil cookieUtil, JwtProvider jwtProvider) {
        this.loginService = loginService;
        this.cookieUtil = cookieUtil;
        this.jwtProvider = jwtProvider;
    }

    @PostMapping("/signup")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public UserResponse signup(@Valid @RequestBody SignupRequest request) {
        return loginService.insertUser(request);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return withTokenCookies(loginService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<UserResponse> refresh(
            @CookieValue(name = CookieUtil.REFRESH_TOKEN_COOKIE, required = false) String refreshToken) {
        return withTokenCookies(loginService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = CookieUtil.REFRESH_TOKEN_COOKIE, required = false) String refreshToken) {
        loginService.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieUtil.expired(CookieUtil.ACCESS_TOKEN_COOKIE).toString())
                .header(HttpHeaders.SET_COOKIE, cookieUtil.expired(CookieUtil.REFRESH_TOKEN_COOKIE).toString())
                .build();
    }

    /** 현재 로그인한 사용자. AuthInterceptor 가 통과시킨 요청만 들어온다. */
    @GetMapping("/me")
    public UserResponse me(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return loginService.selectUser(userId);
    }

    private ResponseEntity<UserResponse> withTokenCookies(LoginResult result) {
        Duration accessMaxAge = jwtProvider.getAccessTokenValidity();
        Duration refreshMaxAge = jwtProvider.getRefreshTokenValidity();
        ResponseCookie access = cookieUtil.accessTokenCookie(result.tokens().accessToken(), accessMaxAge);
        ResponseCookie refresh = cookieUtil.refreshTokenCookie(result.tokens().refreshToken(), refreshMaxAge);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, access.toString())
                .header(HttpHeaders.SET_COOKIE, refresh.toString())
                .body(result.user());
    }
}
