package com.ldh.backend.cmn.banner.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.banner.dao.BannerDAO;
import com.ldh.backend.cmn.banner.dto.BannerRequest;
import com.ldh.backend.cmn.banner.dto.BannerResponse;
import com.ldh.backend.cmn.banner.dto.MainBannerResponse;
import com.ldh.backend.cmn.banner.service.EgovBannerService;
import com.ldh.backend.cmn.banner.util.BannerStatus;
import com.ldh.backend.cmn.banner.vo.BannerVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.util.ImageStore;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 배너관리 비즈니스 로직. */
@Service("bannerService")
@Transactional(readOnly = true)
public class EgovBannerServiceImpl extends EgovAbstractServiceImpl implements EgovBannerService {

    /** 배너 이미지를 둘 하위 폴더. */
    private static final String BANNER_DIR = "banner";

    private final BannerDAO bannerDAO;
    private final ImageStore imageStore;
    private final EgovUserService userService;

    public EgovBannerServiceImpl(BannerDAO bannerDAO, ImageStore imageStore, EgovUserService userService) {
        this.bannerDAO = bannerDAO;
        this.imageStore = imageStore;
        this.userService = userService;
    }

    @Override
    public List<MainBannerResponse> selectMainBannerList() {
        return bannerDAO.selectShowing(LocalDate.now()).stream().map(MainBannerResponse::from).toList();
    }

    @Override
    public List<BannerResponse> selectBannerList() {
        LocalDate today = LocalDate.now();
        return bannerDAO.selectAll().stream().map(banner -> BannerResponse.from(banner, today)).toList();
    }

    @Override
    public BannerResponse selectBanner(Long bannerId) {
        return BannerResponse.from(getBannerOrThrow(bannerId), LocalDate.now());
    }

    @Override
    public StoredImage selectBannerImage(Long userId, Long bannerId) {
        BannerVO banner = getBannerOrThrow(bannerId);
        // 아직 내걸지 않은 행사 배너를 번호만 바꿔 미리 볼 수 있으면 안 된다. 있다는 것도 알리지 않는다.
        if (BannerStatus.of(banner, LocalDate.now()) != BannerStatus.SHOWING && !userService.isAdmin(userId)) {
            throw bannerNotFound();
        }
        return imageStore.read(banner.getImgPath());
    }

    @Override
    @Transactional
    public BannerResponse insertBanner(BannerRequest request, MultipartFile file) {
        WorkHistContext.detail(request.bannerNm().trim());
        checkPeriod(request);
        if (isEmpty(file)) {
            throw new BadRequestException("배너 이미지를 선택하세요.");
        }

        BannerVO banner = new BannerVO();
        applyRequest(banner, request);
        banner.setImgPath(saveImage(file, null));
        bannerDAO.insert(banner);

        leaveaTrace("banner inserted: " + banner.getBannerId());
        return selectBanner(banner.getBannerId());
    }

    @Override
    @Transactional
    public BannerResponse updateBanner(Long bannerId, BannerRequest request, MultipartFile file) {
        BannerVO banner = getBannerOrThrow(bannerId);
        WorkHistContext.detail(WorkHistContext.change(banner.getBannerNm(), request.bannerNm().trim())
                + (banner.getUseYn().equals(request.useYnOrDefault())
                        ? "" : ", 사용여부 " + banner.getUseYn() + " → " + request.useYnOrDefault())
                + (isEmpty(file) ? "" : ", 이미지 교체"));
        checkPeriod(request);

        applyRequest(banner, request);
        if (!isEmpty(file)) {
            banner.setImgPath(saveImage(file, banner.getImgPath()));
        }
        bannerDAO.update(banner);

        leaveaTrace("banner updated: " + bannerId);
        return selectBanner(bannerId);
    }

    @Override
    @Transactional
    public void deleteBanner(Long bannerId) {
        BannerVO banner = getBannerOrThrow(bannerId);
        WorkHistContext.detail(banner.getBannerNm());
        bannerDAO.delete(bannerId);
        cleanUpAfterTransaction(null, banner.getImgPath());
        leaveaTrace("banner deleted: " + bannerId);
    }

    private String saveImage(MultipartFile file, String oldPath) {
        String newPath = imageStore.save(BANNER_DIR, "banner", file);
        cleanUpAfterTransaction(newPath, oldPath);
        return newPath;
    }

    /**
     * 파일은 트랜잭션이 되돌려 주지 않는다. DB 가 확정된 뒤에 쓰지 않게 된 쪽을 지운다.
     * 확정됐으면 옛 이미지를, 되돌려졌으면 방금 저장한 이미지를 지운다.
     */
    private void cleanUpAfterTransaction(String newPath, String oldPath) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                imageStore.deleteQuietly(status == STATUS_COMMITTED ? oldPath : newPath);
            }
        });
    }

    private void applyRequest(BannerVO banner, BannerRequest request) {
        banner.setBannerNm(request.bannerNm().trim());
        banner.setLinkUrl(request.linkUrlOrNull());
        banner.setBannerDc(request.bannerDc());
        banner.setBannerOrdr(request.bannerOrdrOrZero());
        banner.setBgngDe(request.bgngDe());
        banner.setEndDe(request.endDe());
        banner.setUseYn(request.useYnOrDefault());
    }

    private void checkPeriod(BannerRequest request) {
        if (request.bgngDe() != null && request.endDe() != null && request.endDe().isBefore(request.bgngDe())) {
            throw new BadRequestException("게시 종료일이 시작일보다 빠릅니다.");
        }
    }

    private static boolean isEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }

    private BannerVO getBannerOrThrow(Long bannerId) {
        return bannerDAO.selectById(bannerId).orElseThrow(EgovBannerServiceImpl::bannerNotFound);
    }

    private static NotFoundException bannerNotFound() {
        return new NotFoundException("배너를 찾을 수 없습니다.");
    }
}
