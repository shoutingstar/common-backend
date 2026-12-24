package com.ldh.backend.cmn.login.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.login.dto.EmailSendRequest;
import com.ldh.backend.cmn.login.dto.FindIdRequest;
import com.ldh.backend.cmn.login.dto.FindIdResponse;
import com.ldh.backend.cmn.login.dto.PasswordResetRequest;
import com.ldh.backend.cmn.login.dto.EmailVerifyRequest;
import com.ldh.backend.cmn.login.dto.IdCheckResponse;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupOptionsResponse;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.util.ClientIpUtil;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 인증 API.
 * 토큰은 응답 본문이 아니라 httpOnly 쿠키로 내려보낸다.
 */
@RestController
@RequestMapping("/api/auth")
public class EgovLoginController {

    private final EgovLoginService loginService;
    private final EgovUserService userService;
    private final CookieUtil cookieUtil;
    private final JwtProvider jwtProvider;

    public EgovLoginController(EgovLoginService loginService, EgovUserService userService,
            CookieUtil cookieUtil, JwtProvider jwtProvider) {
        this.loginService = loginService;
        this.userService = userService;
        this.cookieUtil = cookieUtil;
        this.jwtProvider = jwtProvider;
    }

    /** 아이디 중복확인. 로그인 전에 쓰므로 열어 둔 경로다. */
    @GetMapping("/check-id")
    public IdCheckResponse checkId(@RequestParam String loginId) {
        return loginService.checkLoginId(loginId);
    }

    /** 이메일 인증코드 발송. */
    @PostMapping("/email/send")
    public ResponseEntity<Void> sendEmailCode(@Valid @RequestBody EmailSendRequest request) {
        loginService.sendEmailCode(request.email(), request.purposeOrDefault());
        return ResponseEntity.noContent().build();
    }

    /** 이메일 인증코드 확인. */
    @PostMapping("/email/verify")
    public ResponseEntity<Void> verifyEmailCode(@Valid @RequestBody EmailVerifyRequest request) {
        loginService.verifyEmailCode(request.email(), request.code(), request.purposeOrDefault());
        return ResponseEntity.noContent().build();
    }

    /** 아이디 찾기. 이메일 인증을 마쳐야 한다. */
    @PostMapping("/find-id")
    public FindIdResponse findId(@Valid @RequestBody FindIdRequest request) {
        return loginService.findLoginId(request.email(), request.code());
    }

    /** 비밀번호 재설정. 이메일 인증을 마쳐야 한다. */
    @PostMapping("/password/reset")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        loginService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/signup")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public UserResponse signup(@Valid @RequestBody SignupRequest request, HttpServletRequest httpRequest) {
        return loginService.insertUser(request, ClientIpUtil.resolve(httpRequest));
    }

    /** 회원가입 화면에서 고를 목록. 로그인 전에 쓰므로 열어 둔 경로다. */
    @GetMapping("/signup-options")
    public SignupOptionsResponse signupOptions() {
        return loginService.selectSignupOptions();
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        // 접속지 IP 를 꺼내는 것은 요청을 다루는 일이라 컨트롤러가 한다.
        return withTokenCookies(loginService.login(request, ClientIpUtil.resolve(httpRequest)));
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
        return userService.selectUser(userId);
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
