package com.ldh.backend.api;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 프론트엔드 ↔ 백엔드 연결 확인용 엔드포인트. */
@RestController
@RequestMapping("/api")
public class HealthController {

    private final String appName;

    public HealthController(@Value("${spring.application.name}") String appName) {
        this.appName = appName;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "app", appName,
                "time", OffsetDateTime.now().toString());
    }
}
