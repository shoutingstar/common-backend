package com.ldh.backend.cmn.code.vo;

import java.time.OffsetDateTime;

/** 공통코드 (cmn_code). */
public class CodeVO {

    private String codeId;
    private String codeNm;
    private String codeDc;
    private Integer codeOrdr;
    /** Y 면 프로그램이 판단에 쓰는 코드다. 화면에서 정하지 못한다. */
    private String sysYn;
    private String useYn;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;
    /** 조회할 때 세어 채운다. 저장하지 않는다. */
    private Integer detailCnt;

    public String getCodeId() {
        return codeId;
    }

    public void setCodeId(String codeId) {
        this.codeId = codeId;
    }

    public String getCodeNm() {
        return codeNm;
    }

    public void setCodeNm(String codeNm) {
        this.codeNm = codeNm;
    }

    public String getCodeDc() {
        return codeDc;
    }

    public void setCodeDc(String codeDc) {
        this.codeDc = codeDc;
    }

    public Integer getCodeOrdr() {
        return codeOrdr;
    }

    public void setCodeOrdr(Integer codeOrdr) {
        this.codeOrdr = codeOrdr;
    }

    public String getSysYn() {
        return sysYn;
    }

    public void setSysYn(String sysYn) {
        this.sysYn = sysYn;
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

    public Integer getDetailCnt() {
        return detailCnt;
    }

    public void setDetailCnt(Integer detailCnt) {
        this.detailCnt = detailCnt;
    }
}
