package com.ldh.backend.cmn.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ldh.backend.cmn.interceptor.AdminInterceptor;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;

/**
 * 인터셉터 등록.
 * /api/** 는 기본적으로 로그인이 필요하고, 아래 경로만 열어 둔다.
 * 시스템 관리 API 는 그 위에 관리자 권한까지 확인한다.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminInterceptor adminInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor, AdminInterceptor adminInterceptor) {
        this.authInterceptor = authInterceptor;
        this.adminInterceptor = adminInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .order(1)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/health",
                        "/api/auth/check-id",
                        "/api/auth/email/send",
                        "/api/auth/email/verify",
                        "/api/auth/find-id",
                        "/api/auth/password/reset",
                        "/api/auth/signup",
                        "/api/auth/login",
                        "/api/auth/refresh",
                        "/api/auth/logout");

        registry.addInterceptor(adminInterceptor)
                .order(2)
                .addPathPatterns(
                        "/api/menus/**",
                        "/api/programs/**",
                        "/api/authorities/**",
                        "/api/users/**")
                // 사이드바에 쓰는 내 메뉴 조회는 모든 로그인 사용자에게 열어 둔다.
                .excludePathPatterns("/api/menus/my");
    }
}
