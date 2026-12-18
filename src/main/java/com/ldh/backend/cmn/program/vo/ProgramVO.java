package com.ldh.backend.cmn.program.vo;

import java.io.Serializable;
import java.time.OffsetDateTime;

/** cmn_program 테이블에 대응하는 VO. */
public class ProgramVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 프로그램 일련번호 */
    private Long programId;
    /** 프로그램명 */
    private String programNm;
    /** 프로그램 URL */
    private String programUrl;
    /** 프로그램 설명 */
    private String programDc;
    /** 사용여부 (Y/N) */
    private String useYn;
    /** 등록일시 */
    private OffsetDateTime regDt;
    /** 수정일시 */
    private OffsetDateTime updDt;

    public Long getProgramId() {
        return programId;
    }

    public void setProgramId(Long programId) {
        this.programId = programId;
    }

    public String getProgramNm() {
        return programNm;
    }

    public void setProgramNm(String programNm) {
        this.programNm = programNm;
    }

    public String getProgramUrl() {
        return programUrl;
    }

    public void setProgramUrl(String programUrl) {
        this.programUrl = programUrl;
    }

    public String getProgramDc() {
        return programDc;
    }

    public void setProgramDc(String programDc) {
        this.programDc = programDc;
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
