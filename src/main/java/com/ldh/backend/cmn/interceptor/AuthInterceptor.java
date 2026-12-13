package com.ldh.backend.cmn.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.util.CookieUtil;
import com.ldh.backend.cmn.util.JwtProvider;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 보호 대상 API 앞에서 Access 토큰을 검증한다.
 * 통과하면 요청 속성에 사용자 일련번호를 담아 컨트롤러가 쓸 수 있게 한다.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** 인증 통과 후 request 에 담기는 사용자 일련번호 키. */
    public static final String USER_ID_ATTRIBUTE = "authUserId";

    private final JwtProvider jwtProvider;

    public AuthInterceptor(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = resolveToken(request);
        if (token == null) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }
        Claims claims = jwtProvider.parse(token, "ACCESS");
        request.setAttribute(USER_ID_ATTRIBUTE, jwtProvider.getUserId(claims));
        return true;
    }

    /** 쿠키를 우선 보고, 없으면 Authorization 헤더도 허용한다(API 도구 테스트용). */
    private String resolveToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (CookieUtil.ACCESS_TOKEN_COOKIE.equals(cookie.getName()) && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
