package com.ldh.backend.cmn.stplat.vo;

import java.time.OffsetDateTime;

/** 약관 동의 기록 (cmn_stplat_agre). */
public class StplatAgreVO {

    private Long stplatAgreId;
    private Long stplatId;
    private Long userId;
    private String loginId;
    private String userNm;
    private String agreYn;
    private OffsetDateTime agreDt;
    private String agreIp;
    /** 약관명·버전·필수여부. 조회할 때 cmn_stplat 에서 채운다. */
    private String stplatNm;
    private Integer verNo;
    private String esntlYn;

    public Long getStplatAgreId() {
        return stplatAgreId;
    }

    public void setStplatAgreId(Long stplatAgreId) {
        this.stplatAgreId = stplatAgreId;
    }

    public Long getStplatId() {
        return stplatId;
    }

    public void setStplatId(Long stplatId) {
        this.stplatId = stplatId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getUserNm() {
        return userNm;
    }

    public void setUserNm(String userNm) {
        this.userNm = userNm;
    }

    public String getAgreYn() {
        return agreYn;
    }

    public void setAgreYn(String agreYn) {
        this.agreYn = agreYn;
    }

    public OffsetDateTime getAgreDt() {
        return agreDt;
    }

    public void setAgreDt(OffsetDateTime agreDt) {
        this.agreDt = agreDt;
    }

    public String getAgreIp() {
        return agreIp;
    }

    public void setAgreIp(String agreIp) {
        this.agreIp = agreIp;
    }

    public String getStplatNm() {
        return stplatNm;
    }

    public void setStplatNm(String stplatNm) {
        this.stplatNm = stplatNm;
    }

    public Integer getVerNo() {
        return verNo;
    }

    public void setVerNo(Integer verNo) {
        this.verNo = verNo;
    }

    public String getEsntlYn() {
        return esntlYn;
    }

    public void setEsntlYn(String esntlYn) {
        this.esntlYn = esntlYn;
    }
}
