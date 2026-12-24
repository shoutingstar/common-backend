package com.ldh.backend.cmn.administcode.vo;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** 행정코드 (cmn_administ_code). */
public class AdministCodeVO {

    private Long administCodeId;
    private String zoneSeCd;
    private String zoneCd;
    private String zoneNm;
    private String upperZoneCd;
    private LocalDate creatDe;
    private LocalDate ablDe;
    private String srcSeCd;
    private String useYn;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;

    public Long getAdministCodeId() {
        return administCodeId;
    }

    public void setAdministCodeId(Long administCodeId) {
        this.administCodeId = administCodeId;
    }

    public String getZoneSeCd() {
        return zoneSeCd;
    }

    public void setZoneSeCd(String zoneSeCd) {
        this.zoneSeCd = zoneSeCd;
    }

    public String getZoneCd() {
        return zoneCd;
    }

    public void setZoneCd(String zoneCd) {
        this.zoneCd = zoneCd;
    }

    public String getZoneNm() {
        return zoneNm;
    }

    public void setZoneNm(String zoneNm) {
        this.zoneNm = zoneNm;
    }

    public String getUpperZoneCd() {
        return upperZoneCd;
    }

    public void setUpperZoneCd(String upperZoneCd) {
        this.upperZoneCd = upperZoneCd;
    }

    public LocalDate getCreatDe() {
        return creatDe;
    }

    public void setCreatDe(LocalDate creatDe) {
        this.creatDe = creatDe;
    }

    public LocalDate getAblDe() {
        return ablDe;
    }

    public void setAblDe(LocalDate ablDe) {
        this.ablDe = ablDe;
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
