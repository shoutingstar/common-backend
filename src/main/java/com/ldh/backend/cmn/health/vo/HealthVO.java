package com.ldh.backend.cmn.health.vo;

import java.io.Serializable;

/**
 * 백엔드 상태 응답 VO.
 * 프론트엔드가 쓰는 JSON 키(status, app, time)를 그대로 유지한다.
 */
public class HealthVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String status;
    private String app;
    private String time;

    public HealthVO() {
    }

    public HealthVO(String status, String app, String time) {
        this.status = status;
        this.app = app;
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApp() {
        return app;
    }

    public void setApp(String app) {
        this.app = app;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
