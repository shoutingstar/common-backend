package com.ldh.backend.cmn.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ldh.backend.cmn.interceptor.AdminInterceptor;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.interceptor.PrvcAccessInterceptor;
import com.ldh.backend.cmn.interceptor.WorkHistInterceptor;

/**
 * 인터셉터 등록.
 * /api/** 는 기본적으로 로그인이 필요하고, 아래 경로만 열어 둔다.
 * 시스템 관리 API 는 그 위에 관리자 권한까지 확인한다.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final PrvcAccessInterceptor prvcAccessInterceptor;
    private final WorkHistInterceptor workHistInterceptor;
    private final AdminInterceptor adminInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor,
            PrvcAccessInterceptor prvcAccessInterceptor, WorkHistInterceptor workHistInterceptor,
            AdminInterceptor adminInterceptor) {
        this.authInterceptor = authInterceptor;
        this.prvcAccessInterceptor = prvcAccessInterceptor;
        this.workHistInterceptor = workHistInterceptor;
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
                        "/api/auth/signup-options",
                        "/api/auth/login",
                        "/api/auth/refresh",
                        "/api/auth/logout",
                        // 회원가입 화면에서 보여 줄 약관
                        "/api/stplats/current");

        // 관리자 확인보다 앞에 둔다. 권한이 없어 막힌 시도도 이력에 남겨야 한다.
        registry.addInterceptor(prvcAccessInterceptor)
                .order(2)
                .addPathPatterns("/api/**");

        registry.addInterceptor(workHistInterceptor)
                .order(3)
                .addPathPatterns("/api/**");

        registry.addInterceptor(adminInterceptor)
                .order(4)
                .addPathPatterns(
                        "/api/menus/**",
                        "/api/programs/**",
                        "/api/authorities/**",
                        "/api/users/**",
                        "/api/depts/**",
                        "/api/jbps/**",
                        "/api/access-hist/**",
                        "/api/access-stats/**",
                        "/api/work-hist/**",
                        "/api/work-auths/**",
                        "/api/auth-hist/**",
                        "/api/administ-codes/**",
                        "/api/banners/**",
                        "/api/inquiries/manage/**",
                        "/api/codes/**",
                        "/api/stplats/**")
                .excludePathPatterns(
                        // 사이드바에 쓰는 내 메뉴 조회는 모든 로그인 사용자에게 열어 둔다.
                        "/api/menus/my",
                        // 메인화면 배너는 모든 로그인 사용자가 본다.
                        "/api/banners/main",
                        "/api/banners/*/image",
                        // 선택란에 늘어놓을 코드 이름은 일반 사용자 화면에서도 쓴다.
                        "/api/codes/*/names",
                        // 약관 내용은 가입하는 사람이, 동의는 로그인한 본인이 쓴다.
                        "/api/stplats/current",
                        "/api/stplats/pending",
                        "/api/stplats/agree",
                        // 마이페이지는 본인 것만 다루므로 권한과 상관없이 열어 둔다.
                        // 대상은 토큰에서 꺼낸 본인이라 남의 정보에 닿지 않는다.
                        "/api/users/me",
                        "/api/users/me/**");
    }
}
