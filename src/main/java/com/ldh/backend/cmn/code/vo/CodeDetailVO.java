package com.ldh.backend.cmn.code.vo;

import java.time.OffsetDateTime;

/** 공통코드 상세 (cmn_code_detail). */
public class CodeDetailVO {

    private String codeId;
    private String dtlCd;
    private String dtlNm;
    private String dtlDc;
    private Integer dtlOrdr;
    private String useYn;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;

    public String getCodeId() {
        return codeId;
    }

    public void setCodeId(String codeId) {
        this.codeId = codeId;
    }

    public String getDtlCd() {
        return dtlCd;
    }

    public void setDtlCd(String dtlCd) {
        this.dtlCd = dtlCd;
    }

    public String getDtlNm() {
        return dtlNm;
    }

    public void setDtlNm(String dtlNm) {
        this.dtlNm = dtlNm;
    }

    public String getDtlDc() {
        return dtlDc;
    }

    public void setDtlDc(String dtlDc) {
        this.dtlDc = dtlDc;
    }

    public Integer getDtlOrdr() {
        return dtlOrdr;
    }

    public void setDtlOrdr(Integer dtlOrdr) {
        this.dtlOrdr = dtlOrdr;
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
}
