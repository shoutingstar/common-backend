package com.ldh.backend.cmn.inquiry.service.impl;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.inquiry.dao.InquiryDAO;
import com.ldh.backend.cmn.inquiry.dto.InquiryAnswerRequest;
import com.ldh.backend.cmn.inquiry.dto.InquiryListResponse;
import com.ldh.backend.cmn.inquiry.dto.InquiryRequest;
import com.ldh.backend.cmn.inquiry.dto.InquiryResponse;
import com.ldh.backend.cmn.inquiry.dto.InquirySearchRequest;
import com.ldh.backend.cmn.inquiry.service.EgovInquiryService;
import com.ldh.backend.cmn.inquiry.util.InquiryStatus;
import com.ldh.backend.cmn.inquiry.vo.InquiryVO;
import com.ldh.backend.cmn.ntcn.service.EgovNtcnService;
import com.ldh.backend.cmn.util.ImageStore;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 문의 비즈니스 로직. */
@Service("inquiryService")
@Transactional(readOnly = true)
public class EgovInquiryServiceImpl extends EgovAbstractServiceImpl implements EgovInquiryService {

    /** 첨부 이미지를 둘 하위 폴더. */
    private static final String INQUIRY_DIR = "inquiry";
    /** 알림을 누르면 갈 화면. 문의한 사람과 관리자가 다르다. */
    private static final String MY_PAGE_URL = "/inquiry";
    private static final String MANAGE_PAGE_URL = "/system/inquiry";

    private final InquiryDAO inquiryDAO;
    private final ImageStore imageStore;
    private final EgovNtcnService ntcnService;

    public EgovInquiryServiceImpl(InquiryDAO inquiryDAO, ImageStore imageStore, EgovNtcnService ntcnService) {
        this.inquiryDAO = inquiryDAO;
        this.imageStore = imageStore;
        this.ntcnService = ntcnService;
    }

    @Override
    public AccessHistPageResponse<InquiryListResponse> selectMyInquiryList(Long userId,
            InquirySearchRequest request) {
        return AccessHistPageResponse.of(
                inquiryDAO.selectMyList(userId, request.offset(), request.sizeOrDefault()).stream()
                        .map(InquiryListResponse::from).toList(),
                request.pageOrFirst(), request.sizeOrDefault(), inquiryDAO.countMyList(userId));
    }

    @Override
    public InquiryResponse selectMyInquiry(Long userId, Long inqryId) {
        return InquiryResponse.forWriter(getMineOrThrow(userId, inqryId));
    }

    @Override
    public StoredImage selectMyInquiryImage(Long userId, Long inqryId) {
        return imageStore.read(getMineOrThrow(userId, inqryId).getImgPath());
    }

    @Override
    @Transactional
    public InquiryResponse insertInquiry(Long userId, InquiryRequest request, MultipartFile file) {
        InquiryVO inquiry = new InquiryVO();
        inquiry.setUserId(userId);
        inquiry.setInqrySj(request.inqrySj().trim());
        inquiry.setInqryCn(request.inqryCn().trim());
        if (!isEmpty(file)) {
            inquiry.setImgPath(saveImage(userId, file, null));
        }
        inquiryDAO.insert(inquiry);
        WorkHistContext.detail(inquiry.getInqrySj());
        ntcnService.insertNtcnForAdmins(userId, "새 문의가 등록되었습니다.", inquiry.getInqrySj(), MANAGE_PAGE_URL);

        leaveaTrace("inquiry inserted: " + inquiry.getInqryId());
        return selectMyInquiry(userId, inquiry.getInqryId());
    }

    @Override
    @Transactional
    public InquiryResponse updateInquiry(Long userId, Long inqryId, InquiryRequest request, MultipartFile file) {
        InquiryVO inquiry = getMineOrThrow(userId, inqryId);
        WorkHistContext.detail(WorkHistContext.change(inquiry.getInqrySj(), request.inqrySj().trim()));

        inquiry.setInqrySj(request.inqrySj().trim());
        inquiry.setInqryCn(request.inqryCn().trim());
        String oldPath = inquiry.getImgPath();
        if (!isEmpty(file)) {
            inquiry.setImgPath(saveImage(userId, file, oldPath));
        } else if (request.removeImage()) {
            inquiry.setImgPath(null);
            imageStore.cleanUpAfterTransaction(null, oldPath);
        }
        // 고치는 사이 답변이 달릴 수 있다. 답변과 다른 질문이 남지 않게 SQL 에서 한 번 더 가른다.
        if (inquiryDAO.updateWaiting(inquiry) == 0) {
            throw new DuplicateException("이미 답변이 달린 문의는 고칠 수 없습니다.");
        }

        leaveaTrace("inquiry updated: " + inqryId);
        return selectMyInquiry(userId, inqryId);
    }

    @Override
    @Transactional
    public void deleteInquiry(Long userId, Long inqryId) {
        InquiryVO inquiry = getMineOrThrow(userId, inqryId);
        WorkHistContext.detail(inquiry.getInqrySj());
        if (inquiryDAO.deleteWaiting(inqryId) == 0) {
            throw new DuplicateException("이미 답변이 달린 문의는 지울 수 없습니다.");
        }
        imageStore.cleanUpAfterTransaction(null, inquiry.getImgPath());
        leaveaTrace("inquiry deleted: " + inqryId);
    }

    @Override
    public AccessHistPageResponse<InquiryListResponse> selectInquiryListForAdmin(InquirySearchRequest request) {
        String prcsSttsCd = request.prcsSttsCdOrNull();
        String pattern = request.patternOrNull();
        return AccessHistPageResponse.of(
                inquiryDAO.selectList(prcsSttsCd, pattern, request.offset(), request.sizeOrDefault()).stream()
                        .map(InquiryListResponse::from).toList(),
                request.pageOrFirst(), request.sizeOrDefault(), inquiryDAO.countList(prcsSttsCd, pattern));
    }

    @Override
    public InquiryResponse selectInquiryForAdmin(Long inqryId) {
        return InquiryResponse.forAdmin(getInquiryOrThrow(inqryId));
    }

    @Override
    public StoredImage selectInquiryImageForAdmin(Long inqryId) {
        return imageStore.read(getInquiryOrThrow(inqryId).getImgPath());
    }

    @Override
    @Transactional
    public InquiryResponse updateAnswer(Long adminUserId, Long inqryId, InquiryAnswerRequest request) {
        InquiryVO inquiry = getInquiryOrThrow(inqryId);
        WorkHistContext.target(PrvcSubject.label(inquiry.getUserNm(), inquiry.getLoginId()));
        boolean edited = InquiryStatus.ANSWERED.equals(request.prcsSttsCd());
        WorkHistContext.detail(inquiry.getInqrySj() + (edited ? " (답변 수정)" : ""));

        if (inquiryDAO.updateAnswer(inqryId, request.answerCn().trim(), adminUserId, request.prcsSttsCd()) == 0) {
            throw new DuplicateException("그 사이 다른 관리자가 답변했습니다. 다시 열어 확인하세요.");
        }
        if (!inquiry.getUserId().equals(adminUserId)) {
            ntcnService.insertNtcn(inquiry.getUserId(),
                    edited ? "문의 답변이 수정되었습니다." : "문의에 답변이 달렸습니다.", inquiry.getInqrySj(), MY_PAGE_URL);
        }

        leaveaTrace("inquiry answered: " + inqryId + ", by=" + adminUserId);
        return selectInquiryForAdmin(inqryId);
    }

    private String saveImage(Long userId, MultipartFile file, String oldPath) {
        String newPath = imageStore.save(INQUIRY_DIR, String.valueOf(userId), file);
        imageStore.cleanUpAfterTransaction(newPath, oldPath);
        return newPath;
    }

    private static boolean isEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }

    /** 남의 문의는 403 이 아니라 404 로 막는다. 403 은 그 번호의 문의가 있다고 알려 주는 셈이다. */
    private InquiryVO getMineOrThrow(Long userId, Long inqryId) {
        return inquiryDAO.selectById(inqryId)
                .filter(inquiry -> inquiry.getUserId().equals(userId))
                .orElseThrow(EgovInquiryServiceImpl::inquiryNotFound);
    }

    private InquiryVO getInquiryOrThrow(Long inqryId) {
        return inquiryDAO.selectById(inqryId).orElseThrow(EgovInquiryServiceImpl::inquiryNotFound);
    }

    private static NotFoundException inquiryNotFound() {
        return new NotFoundException("문의를 찾을 수 없습니다.");
    }
}
