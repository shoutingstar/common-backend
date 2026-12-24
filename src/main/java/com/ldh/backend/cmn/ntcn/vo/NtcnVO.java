package com.ldh.backend.cmn.ntcn.vo;

import java.time.OffsetDateTime;

/** 알림 한 건 (cmn_ntcn). 받는 사람마다 한 줄이다. */
public class NtcnVO {

    private Long ntcnId;
    private Long userId;
    private String ntcnSj;
    private String ntcnCn;
    private String linkUrl;
    private OffsetDateTime readDt;
    private OffsetDateTime regDt;

    public Long getNtcnId() {
        return ntcnId;
    }

    public void setNtcnId(Long ntcnId) {
        this.ntcnId = ntcnId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getNtcnSj() {
        return ntcnSj;
    }

    public void setNtcnSj(String ntcnSj) {
        this.ntcnSj = ntcnSj;
    }

    public String getNtcnCn() {
        return ntcnCn;
    }

    public void setNtcnCn(String ntcnCn) {
        this.ntcnCn = ntcnCn;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public OffsetDateTime getReadDt() {
        return readDt;
    }

    public void setReadDt(OffsetDateTime readDt) {
        this.readDt = readDt;
    }

    public OffsetDateTime getRegDt() {
        return regDt;
    }

    public void setRegDt(OffsetDateTime regDt) {
        this.regDt = regDt;
    }
}
