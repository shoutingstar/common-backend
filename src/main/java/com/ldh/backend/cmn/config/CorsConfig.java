package com.ldh.backend.cmn.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 개발 중 React(Vite) dev server 에서 직접 호출할 때를 위한 CORS 설정.
 * Vite proxy 를 쓰면 동일 출처가 되어 CORS 가 필요 없지만, 둘 다 가능하게 열어 둔다.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public CorsConfig(@Value("${app.cors.allowed-origins:http://localhost:5173}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                // 엑셀 다운로드에서 파일명을 읽으려면 이 헤더가 보여야 한다.
                // CORS 는 기본으로 응답 헤더를 가려서, 열어 주지 않으면 화면이 읽지 못한다.
                .exposedHeaders("Content-Disposition")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
