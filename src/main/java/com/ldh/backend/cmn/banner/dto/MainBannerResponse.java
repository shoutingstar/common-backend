package com.ldh.backend.cmn.banner.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.banner.vo.BannerVO;

/** 메인화면에 그릴 배너. 모든 로그인 사용자가 받으므로 그리는 데 필요한 것만 담는다. */
public record MainBannerResponse(Long bannerId, String bannerNm, String linkUrl, long imgVer) {

    public static MainBannerResponse from(BannerVO vo) {
        return new MainBannerResponse(vo.getBannerId(), vo.getBannerNm(), vo.getLinkUrl(), imageVersion(vo));
    }

    static long imageVersion(BannerVO vo) {
        OffsetDateTime changed = vo.getUpdDt() != null ? vo.getUpdDt() : vo.getRegDt();
        return changed.toInstant().toEpochMilli();
    }
}
