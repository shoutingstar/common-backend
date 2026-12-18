package com.ldh.backend.cmn.health.service;

import com.ldh.backend.cmn.health.vo.HealthVO;

/** 프론트엔드 ↔ 백엔드 연결 확인용 공통 서비스 인터페이스. */
public interface EgovHealthService {

    /** 현재 애플리케이션 상태를 조회한다. */
    HealthVO selectHealth();
}
