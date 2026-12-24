package com.ldh.backend.cmn.banner.util;

import java.time.LocalDate;

import com.ldh.backend.cmn.banner.vo.BannerVO;

/** 배너가 지금 메인화면에 나오는지. 사용여부와 게시기간으로 정해지므로 저장하지 않고 그때그때 구한다. */
public enum BannerStatus {

    SHOWING("게시중"),
    WAITING("게시예정"),
    ENDED("게시종료"),
    OFF("미사용");

    private final String label;

    BannerStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** 시작일과 종료일은 그날을 포함한다. BannerDAO.selectShowing 의 조건과 같아야 한다. */
    public static BannerStatus of(BannerVO banner, LocalDate today) {
        if (!"Y".equals(banner.getUseYn())) {
            return OFF;
        }
        if (banner.getBgngDe() != null && today.isBefore(banner.getBgngDe())) {
            return WAITING;
        }
        if (banner.getEndDe() != null && today.isAfter(banner.getEndDe())) {
            return ENDED;
        }
        return SHOWING;
    }
}
