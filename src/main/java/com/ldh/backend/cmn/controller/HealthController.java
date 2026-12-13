package com.ldh.backend.cmn.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.service.EgovHealthService;
import com.ldh.backend.cmn.vo.HealthVO;

/** 프론트엔드 ↔ 백엔드 연결 확인용 엔드포인트. */
@RestController
@RequestMapping("/api")
public class HealthController {

    private final EgovHealthService healthService;

    public HealthController(EgovHealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/health")
    public HealthVO health() {
        return healthService.selectHealth();
    }
}
