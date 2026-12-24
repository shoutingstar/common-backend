package com.ldh.backend.cmn.banner.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.ldh.backend.cmn.banner.util.BannerStatus;
import com.ldh.backend.cmn.banner.vo.BannerVO;

/**
 * 관리 화면용 배너 응답. 이미지 파일 경로는 내려보내지 않는다.
 *
 * @param imgVer 이미지 주소에 붙일 값. 배너를 고치면 바뀌어 브라우저가 옛 이미지를 쓰지 않는다.
 */
public record BannerResponse(
        Long bannerId,
        String bannerNm,
        String linkUrl,
        String bannerDc,
        int bannerOrdr,
        LocalDate bgngDe,
        LocalDate endDe,
        String useYn,
        String dispSttsCd,
        String dispSttsNm,
        long imgVer,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    public static BannerResponse from(BannerVO vo, LocalDate today) {
        BannerStatus status = BannerStatus.of(vo, today);
        return new BannerResponse(
                vo.getBannerId(),
                vo.getBannerNm(),
                vo.getLinkUrl(),
                vo.getBannerDc(),
                vo.getBannerOrdr(),
                vo.getBgngDe(),
                vo.getEndDe(),
                vo.getUseYn(),
                status.name(),
                status.label(),
                MainBannerResponse.imageVersion(vo),
                vo.getRegDt(),
                vo.getUpdDt());
    }
}
