package com.ldh.backend.cmn.banner.controller;

import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.banner.dto.BannerRequest;
import com.ldh.backend.cmn.banner.dto.BannerResponse;
import com.ldh.backend.cmn.banner.dto.MainBannerResponse;
import com.ldh.backend.cmn.banner.service.EgovBannerService;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 배너 API.
 *
 * {@code /main} 과 {@code /{bannerId}/image} 는 로그인한 모두가 쓰고, 나머지는 관리자 전용이다
 * (WebMvcConfig 의 adminInterceptor 가 가른다).
 * 등록과 수정은 값(banner, JSON)과 이미지(file)를 함께 받는 multipart 요청이다.
 */
@RestController
@RequestMapping("/api/banners")
public class EgovBannerController {

    /** 배너관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/banner";

    private final EgovBannerService bannerService;

    public EgovBannerController(EgovBannerService bannerService) {
        this.bannerService = bannerService;
    }

    /** 메인화면 하단에 지금 보여 줄 배너. */
    @GetMapping("/main")
    public List<MainBannerResponse> mainBanners() {
        return bannerService.selectMainBannerList();
    }

    /**
     * 배너 이미지.
     *
     * Content-Type 은 파일 내용으로 판정한 값을 직접 달고 nosniff 를 붙인다.
     * 화면이 주소에 버전(imgVer)을 붙여 부르므로 잠시 캐시해도 바뀐 이미지가 바로 보인다.
     */
    @GetMapping("/{bannerId}/image")
    public ResponseEntity<byte[]> image(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long bannerId) {
        StoredImage image = bannerService.selectBannerImage(userId, bannerId);
        if (image == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Disposition", "inline")
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .body(image.bytes());
    }

    @GetMapping
    public List<BannerResponse> list() {
        return bannerService.selectBannerList();
    }

    @GetMapping("/{bannerId}")
    public BannerResponse detail(@PathVariable Long bannerId) {
        return bannerService.selectBanner(bannerId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BANNER, type = WorkHistCode.TYPE_CREATE,
            work = "배너 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public BannerResponse create(@Valid @RequestPart("banner") BannerRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return bannerService.insertBanner(request, file);
    }

    /** 이미지를 함께 보내지 않으면 쓰던 이미지를 그대로 둔다. */
    @PutMapping(value = "/{bannerId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BANNER, type = WorkHistCode.TYPE_UPDATE,
            work = "배너 수정")
    public BannerResponse update(@PathVariable Long bannerId,
            @Valid @RequestPart("banner") BannerRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return bannerService.updateBanner(bannerId, request, file);
    }

    @DeleteMapping("/{bannerId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BANNER, type = WorkHistCode.TYPE_DELETE,
            work = "배너 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long bannerId) {
        bannerService.deleteBanner(bannerId);
    }
}
