package com.ldh.backend.cmn.accesshist.vo;

/** 로그인 이력을 구간별로 센 값. */
public class AccessStatsVO {

    private String label;
    private long successCnt;
    private long failCnt;
    private long userCnt;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public long getSuccessCnt() {
        return successCnt;
    }

    public void setSuccessCnt(long successCnt) {
        this.successCnt = successCnt;
    }

    public long getFailCnt() {
        return failCnt;
    }

    public void setFailCnt(long failCnt) {
        this.failCnt = failCnt;
    }

    public long getUserCnt() {
        return userCnt;
    }

    public void setUserCnt(long userCnt) {
        this.userCnt = userCnt;
    }
}
