package com.ldh.backend.cmn.health.service.impl;

import java.time.OffsetDateTime;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ldh.backend.cmn.health.service.EgovHealthService;
import com.ldh.backend.cmn.health.vo.HealthVO;

/** 상태 조회 비즈니스 로직. */
@Service("healthService")
public class EgovHealthServiceImpl extends EgovAbstractServiceImpl implements EgovHealthService {

    private final String appName;

    public EgovHealthServiceImpl(@Value("${spring.application.name}") String appName) {
        this.appName = appName;
    }

    @Override
    public HealthVO selectHealth() {
        return new HealthVO("UP", appName, OffsetDateTime.now().toString());
    }
}
