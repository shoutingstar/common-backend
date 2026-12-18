package com.ldh.backend.cmn.login.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_email_auth 테이블에 대응하는 VO. */
public class EmailAuthVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 이메일 인증 일련번호 */
    private Long emailAuthId;
    /** 인증 대상 이메일 */
    private String email;
    /** 인증 목적 (SIGNUP / FIND_ID / RESET_PW) */
    private String purpose;
    /** 인증코드 */
    private String vrfcCd;
    /** 인증코드 만료일시 */
    private OffsetDateTime expireDt;
    /** 인증완료여부 (Y/N) */
    private String vrfcYn;
    /** 인증코드 입력 시도 횟수 */
    private int tryCnt;
    /** 등록일시 */
    private OffsetDateTime regDt;

    public EmailAuthVO() {
    }

    public EmailAuthVO(String email, String purpose, String vrfcCd, OffsetDateTime expireDt) {
        this.email = email;
        this.purpose = purpose;
        this.vrfcCd = vrfcCd;
        this.expireDt = expireDt;
    }

    public Long getEmailAuthId() {
        return emailAuthId;
    }

    public void setEmailAuthId(Long emailAuthId) {
        this.emailAuthId = emailAuthId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getVrfcCd() {
        return vrfcCd;
    }

    public void setVrfcCd(String vrfcCd) {
        this.vrfcCd = vrfcCd;
    }

    public OffsetDateTime getExpireDt() {
        return expireDt;
    }

    public void setExpireDt(OffsetDateTime expireDt) {
        this.expireDt = expireDt;
    }

    public String getVrfcYn() {
        return vrfcYn;
    }

    public void setVrfcYn(String vrfcYn) {
        this.vrfcYn = vrfcYn;
    }

    public int getTryCnt() {
        return tryCnt;
    }

    public void setTryCnt(int tryCnt) {
        this.tryCnt = tryCnt;
    }

    public OffsetDateTime getRegDt() {
        return regDt;
    }

    public void setRegDt(OffsetDateTime regDt) {
        this.regDt = regDt;
    }

    /** 만료되었는지. */
    public boolean isExpired() {
        return expireDt == null || expireDt.isBefore(OffsetDateTime.now());
    }
}
