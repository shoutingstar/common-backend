package com.ldh.backend.cmn.banner.vo;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** 배너 (cmn_banner). */
public class BannerVO {

    private Long bannerId;
    private String bannerNm;
    private String linkUrl;
    private String imgPath;
    private String bannerDc;
    private int bannerOrdr;
    private LocalDate bgngDe;
    private LocalDate endDe;
    private String useYn;
    private OffsetDateTime regDt;
    private OffsetDateTime updDt;

    public Long getBannerId() {
        return bannerId;
    }

    public void setBannerId(Long bannerId) {
        this.bannerId = bannerId;
    }

    public String getBannerNm() {
        return bannerNm;
    }

    public void setBannerNm(String bannerNm) {
        this.bannerNm = bannerNm;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public String getImgPath() {
        return imgPath;
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }

    public String getBannerDc() {
        return bannerDc;
    }

    public void setBannerDc(String bannerDc) {
        this.bannerDc = bannerDc;
    }

    public int getBannerOrdr() {
        return bannerOrdr;
    }

    public void setBannerOrdr(int bannerOrdr) {
        this.bannerOrdr = bannerOrdr;
    }

    public LocalDate getBgngDe() {
        return bgngDe;
    }

    public void setBgngDe(LocalDate bgngDe) {
        this.bgngDe = bgngDe;
    }

    public LocalDate getEndDe() {
        return endDe;
    }

    public void setEndDe(LocalDate endDe) {
        this.endDe = endDe;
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
