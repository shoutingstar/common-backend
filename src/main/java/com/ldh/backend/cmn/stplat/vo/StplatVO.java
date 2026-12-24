package com.ldh.backend.cmn.stplat.vo;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** 약관 버전 하나 (cmn_stplat). */
public class StplatVO {

    private Long stplatId;
    /** 어느 약관의 버전인지. 조회하면 첫 버전에는 자기 번호가 들어온다. */
    private Long frstStplatId;
    private Integer verNo;
    private String stplatNm;
    private String stplatCn;
    private String esntlYn;
    private LocalDate aplcDe;
    private String useYn;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;
    /** 동의한 사람 수. 목록을 조회할 때 세어 채운다. */
    private Integer agreCnt;

    public Long getStplatId() {
        return stplatId;
    }

    public void setStplatId(Long stplatId) {
        this.stplatId = stplatId;
    }

    public Long getFrstStplatId() {
        return frstStplatId;
    }

    public void setFrstStplatId(Long frstStplatId) {
        this.frstStplatId = frstStplatId;
    }

    public Integer getVerNo() {
        return verNo;
    }

    public void setVerNo(Integer verNo) {
        this.verNo = verNo;
    }

    public String getStplatNm() {
        return stplatNm;
    }

    public void setStplatNm(String stplatNm) {
        this.stplatNm = stplatNm;
    }

    public String getStplatCn() {
        return stplatCn;
    }

    public void setStplatCn(String stplatCn) {
        this.stplatCn = stplatCn;
    }

    public String getEsntlYn() {
        return esntlYn;
    }

    public void setEsntlYn(String esntlYn) {
        this.esntlYn = esntlYn;
    }

    public LocalDate getAplcDe() {
        return aplcDe;
    }

    public void setAplcDe(LocalDate aplcDe) {
        this.aplcDe = aplcDe;
    }

    public String getUseYn() {
        return useYn;
    }

    public void setUseYn(String useYn) {
        this.useYn = useYn;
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

    public Integer getAgreCnt() {
        return agreCnt;
    }

    public void setAgreCnt(Integer agreCnt) {
        this.agreCnt = agreCnt;
    }
}
