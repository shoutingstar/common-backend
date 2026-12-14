package com.ldh.backend.cmn.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.service.EgovAuthorityService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 관리자 전용 API 앞에서 권한을 확인한다. AuthInterceptor 다음에 돈다.
 *
 * 권한은 토큰이 아니라 DB 에서 매번 읽는다. 관리자가 어떤 사용자의 권한을 내렸을 때
 * 그 사용자가 들고 있는 토큰이 만료될 때까지 기다리지 않고 바로 막기 위해서다.
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private final EgovAuthorityService authorityService;

    public AdminInterceptor(EgovAuthorityService authorityService) {
        this.authorityService = authorityService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        Object userId = request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        if (!(userId instanceof Long id)) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }
        if (!authorityService.isAdmin(id)) {
            throw new ForbiddenException("관리자 권한이 필요합니다.");
        }
        return true;
    }
}
