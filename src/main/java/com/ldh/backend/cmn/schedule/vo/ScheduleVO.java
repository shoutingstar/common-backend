package com.ldh.backend.cmn.schedule.vo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** cmn_schedule 테이블에 대응하는 VO. */
public class ScheduleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 일정 일련번호 */
    private Long schdlId;
    /** 일정구분코드 (01 개인일정, 02 전사공용일정) */
    private String schdlSeCd;
    /** 등록자 사용자 일련번호 */
    private Long userId;
    /** 일정명 */
    private String schdlNm;
    /** 일정내용 */
    private String schdlCn;
    /** 일정장소 */
    private String schdlPlace;
    /** 일정 시작일자 */
    private LocalDate bgnDe;
    /** 일정 종료일자 */
    private LocalDate endDe;
    /** 일정 시작시각 (HH:MM) */
    private String bgnTm;
    /** 일정 종료시각 (HH:MM) */
    private String endTm;
    /** 종일여부 (Y/N) */
    private String aldayYn;
    /** 사용여부 (Y/N) */
    private String useYn;
    /** 등록일시 */
    private OffsetDateTime regDt;
    /** 수정일시 */
    private OffsetDateTime updDt;

    /** 조인해서 가져오는 등록자 이름 (cmn_schedule 컬럼은 아니다) */
    private String userNm;

    public Long getSchdlId() {
        return schdlId;
    }

    public void setSchdlId(Long schdlId) {
        this.schdlId = schdlId;
    }

    public String getSchdlSeCd() {
        return schdlSeCd;
    }

    public void setSchdlSeCd(String schdlSeCd) {
        this.schdlSeCd = schdlSeCd;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getSchdlNm() {
        return schdlNm;
    }

    public void setSchdlNm(String schdlNm) {
        this.schdlNm = schdlNm;
    }

    public String getSchdlCn() {
        return schdlCn;
    }

    public void setSchdlCn(String schdlCn) {
        this.schdlCn = schdlCn;
    }

    public String getSchdlPlace() {
        return schdlPlace;
    }

    public void setSchdlPlace(String schdlPlace) {
        this.schdlPlace = schdlPlace;
    }

    public LocalDate getBgnDe() {
        return bgnDe;
    }

    public void setBgnDe(LocalDate bgnDe) {
        this.bgnDe = bgnDe;
    }

    public LocalDate getEndDe() {
        return endDe;
    }

    public void setEndDe(LocalDate endDe) {
        this.endDe = endDe;
    }

    public String getBgnTm() {
        return bgnTm;
    }

    public void setBgnTm(String bgnTm) {
        this.bgnTm = bgnTm;
    }

    public String getEndTm() {
        return endTm;
    }

    public void setEndTm(String endTm) {
        this.endTm = endTm;
    }

    public String getAldayYn() {
        return aldayYn;
    }

    public void setAldayYn(String aldayYn) {
        this.aldayYn = aldayYn;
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

    public String getUserNm() {
        return userNm;
    }

    public void setUserNm(String userNm) {
        this.userNm = userNm;
    }
}
