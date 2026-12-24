package com.ldh.backend.cmn.inquiry.vo;

import java.time.OffsetDateTime;

/** 문의 (cmn_inquiry). */
public class InquiryVO {

    private Long inqryId;
    private Long userId;
    /** cmn_user 를 조인해 채운다. 저장하지 않는다. */
    private String loginId;
    private String userNm;
    private String deptNm;
    private String inqrySj;
    private String inqryCn;
    private String imgPath;
    private String prcsSttsCd;
    private String answerCn;
    private Long answerUserId;
    /** cmn_user 를 조인해 채운다. 저장하지 않는다. */
    private String answerUserNm;
    private OffsetDateTime answerDt;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;

    public Long getInqryId() {
        return inqryId;
    }

    public void setInqryId(Long inqryId) {
        this.inqryId = inqryId;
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

    public String getDeptNm() {
        return deptNm;
    }

    public void setDeptNm(String deptNm) {
        this.deptNm = deptNm;
    }

    public String getInqrySj() {
        return inqrySj;
    }

    public void setInqrySj(String inqrySj) {
        this.inqrySj = inqrySj;
    }

    public String getInqryCn() {
        return inqryCn;
    }

    public void setInqryCn(String inqryCn) {
        this.inqryCn = inqryCn;
    }

    public String getImgPath() {
        return imgPath;
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }

    public String getPrcsSttsCd() {
        return prcsSttsCd;
    }

    public void setPrcsSttsCd(String prcsSttsCd) {
        this.prcsSttsCd = prcsSttsCd;
    }

    public String getAnswerCn() {
        return answerCn;
    }

    public void setAnswerCn(String answerCn) {
        this.answerCn = answerCn;
    }

    public Long getAnswerUserId() {
        return answerUserId;
    }

    public void setAnswerUserId(Long answerUserId) {
        this.answerUserId = answerUserId;
    }

    public String getAnswerUserNm() {
        return answerUserNm;
    }

    public void setAnswerUserNm(String answerUserNm) {
        this.answerUserNm = answerUserNm;
    }

    public OffsetDateTime getAnswerDt() {
        return answerDt;
    }

    public void setAnswerDt(OffsetDateTime answerDt) {
        this.answerDt = answerDt;
    }

    public OffsetDateTime getRegDt() {
        return regDt;
    }

    public void setRegDt(OffsetDateTime regDt) {
        this.regDt = regDt;
    }

    public OffsetDateTime getUpdDt() {
        return updDt;
    }

    public void setUpdDt(OffsetDateTime updDt) {
        this.updDt = updDt;
    }
}
