package com.ldh.backend.cmn.bbs.vo;

import java.time.OffsetDateTime;

/** 게시글 (cmn_bbs). */
public class BbsVO {

    private Long bbsId;
    private String bbsSeCd;
    private Long userId;
    /** 작성자의 아이디와 이름. 조회할 때 cmn_user 에서 채운다. */
    private String loginId;
    private String userNm;
    private String bbsSj;
    private String bbsCn;
    private String topFixYn;
    private Integer inqireCo;
    /** 목록을 조회할 때 세어 채운다. 저장하지 않는다. */
    private Integer fileCnt;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;

    public Long getBbsId() {
        return bbsId;
    }

    public void setBbsId(Long bbsId) {
        this.bbsId = bbsId;
    }

    public String getBbsSeCd() {
        return bbsSeCd;
    }

    public void setBbsSeCd(String bbsSeCd) {
        this.bbsSeCd = bbsSeCd;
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

    public String getBbsSj() {
        return bbsSj;
    }

    public void setBbsSj(String bbsSj) {
        this.bbsSj = bbsSj;
    }

    public String getBbsCn() {
        return bbsCn;
    }

    public void setBbsCn(String bbsCn) {
        this.bbsCn = bbsCn;
    }

    public String getTopFixYn() {
        return topFixYn;
    }

    public void setTopFixYn(String topFixYn) {
        this.topFixYn = topFixYn;
    }

    public Integer getInqireCo() {
        return inqireCo;
    }

    public void setInqireCo(Integer inqireCo) {
        this.inqireCo = inqireCo;
    }

    public Integer getFileCnt() {
        return fileCnt;
    }

    public void setFileCnt(Integer fileCnt) {
        this.fileCnt = fileCnt;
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
