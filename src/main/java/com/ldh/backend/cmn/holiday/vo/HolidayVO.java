package com.ldh.backend.cmn.holiday.vo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** cmn_holiday 테이블에 대응하는 VO. */
public class HolidayVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 휴일 일련번호 */
    private Long hldyId;
    /** 휴일일자 */
    private LocalDate hldyDe;
    /** 휴일명 */
    private String hldyNm;
    /** 휴일구분코드 (01 법정공휴일, 02 임시공휴일, 03 회사지정휴일) */
    private String hldySeCd;
    /** 휴일설명 */
    private String hldyDc;
    /** 출처구분코드 (01 공공데이터 API, 02 직접등록) */
    private String srcSeCd;
    /** 사용여부 (Y/N) */
    private String useYn;
    /** 등록자 사용자 일련번호 */
    private Long regUserId;
    /** 등록일시 */
    private OffsetDateTime regDt;
    /** 수정일시 */
    private OffsetDateTime updDt;

    public Long getHldyId() {
        return hldyId;
    }

    public void setHldyId(Long hldyId) {
        this.hldyId = hldyId;
    }

    public LocalDate getHldyDe() {
        return hldyDe;
    }

    public void setHldyDe(LocalDate hldyDe) {
        this.hldyDe = hldyDe;
    }

    public String getHldyNm() {
        return hldyNm;
    }

    public void setHldyNm(String hldyNm) {
        this.hldyNm = hldyNm;
    }

    public String getHldySeCd() {
        return hldySeCd;
    }

    public void setHldySeCd(String hldySeCd) {
        this.hldySeCd = hldySeCd;
    }

    public String getHldyDc() {
        return hldyDc;
    }

    public void setHldyDc(String hldyDc) {
        this.hldyDc = hldyDc;
    }

    public String getSrcSeCd() {
        return srcSeCd;
    }

    public void setSrcSeCd(String srcSeCd) {
        this.srcSeCd = srcSeCd;
    }

    public String getUseYn() {
        return useYn;
    }

    public void setUseYn(String useYn) {
        this.useYn = useYn;
    }

    public Long getRegUserId() {
        return regUserId;
    }

    public void setRegUserId(Long regUserId) {
        this.regUserId = regUserId;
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
