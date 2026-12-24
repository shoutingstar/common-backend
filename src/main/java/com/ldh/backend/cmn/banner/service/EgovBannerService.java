package com.ldh.backend.cmn.banner.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.banner.dto.BannerRequest;
import com.ldh.backend.cmn.banner.dto.BannerResponse;
import com.ldh.backend.cmn.banner.dto.MainBannerResponse;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;

/** 배너관리 서비스. */
public interface EgovBannerService {

    /** 메인화면 하단에 지금 보여 줄 배너. */
    List<MainBannerResponse> selectMainBannerList();

    /** 관리 화면용 전체 목록. */
    List<BannerResponse> selectBannerList();

    BannerResponse selectBanner(Long bannerId);

    /** 배너 이미지. 게시 중이 아닌 배너의 이미지는 관리자만 볼 수 있다. */
    StoredImage selectBannerImage(Long userId, Long bannerId);

    BannerResponse insertBanner(BannerRequest request, MultipartFile file);

    /** 이미지를 보내지 않으면 쓰던 것을 그대로 둔다. */
    BannerResponse updateBanner(Long bannerId, BannerRequest request, MultipartFile file);

    void deleteBanner(Long bannerId);
}
