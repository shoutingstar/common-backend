package com.ldh.backend.cmn.inquiry.service;

import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.inquiry.dto.InquiryAnswerRequest;
import com.ldh.backend.cmn.inquiry.dto.InquiryListResponse;
import com.ldh.backend.cmn.inquiry.dto.InquiryRequest;
import com.ldh.backend.cmn.inquiry.dto.InquiryResponse;
import com.ldh.backend.cmn.inquiry.dto.InquirySearchRequest;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;

/**
 * 문의 서비스.
 *
 * userId 를 받는 메서드는 그 사람의 문의만 다룬다. 남의 것은 없는 것으로 본다.
 * 이름에 ForAdmin 이 붙거나 답변하는 메서드는 관리자 전용 경로에서만 부른다.
 */
public interface EgovInquiryService {

    AccessHistPageResponse<InquiryListResponse> selectMyInquiryList(Long userId, InquirySearchRequest request);

    InquiryResponse selectMyInquiry(Long userId, Long inqryId);

    /** 첨부 이미지. 없으면 null. */
    StoredImage selectMyInquiryImage(Long userId, Long inqryId);

    InquiryResponse insertInquiry(Long userId, InquiryRequest request, MultipartFile file);

    /** 답변이 달리기 전에만 고칠 수 있다. */
    InquiryResponse updateInquiry(Long userId, Long inqryId, InquiryRequest request, MultipartFile file);

    /** 답변이 달리기 전에만 지울 수 있다. */
    void deleteInquiry(Long userId, Long inqryId);

    AccessHistPageResponse<InquiryListResponse> selectInquiryListForAdmin(InquirySearchRequest request);

    InquiryResponse selectInquiryForAdmin(Long inqryId);

    StoredImage selectInquiryImageForAdmin(Long inqryId);

    /** 답변을 쓰거나 고친다. */
    InquiryResponse updateAnswer(Long adminUserId, Long inqryId, InquiryAnswerRequest request);
}
