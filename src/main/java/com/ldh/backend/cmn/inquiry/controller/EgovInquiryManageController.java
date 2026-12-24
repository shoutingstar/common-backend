package com.ldh.backend.cmn.inquiry.controller;

import java.util.Collections;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.inquiry.dto.InquiryAnswerRequest;
import com.ldh.backend.cmn.inquiry.dto.InquiryListResponse;
import com.ldh.backend.cmn.inquiry.dto.InquiryResponse;
import com.ldh.backend.cmn.inquiry.dto.InquirySearchRequest;
import com.ldh.backend.cmn.inquiry.service.EgovInquiryService;
import com.ldh.backend.cmn.inquiry.util.InquiryImageResponse;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 문의관리 API. 전부 관리자 전용이다 (WebMvcConfig 의 adminInterceptor 가 막는다).
 * 남의 이름과 문의 내용을 보는 일이라 모두 개인정보 접속이력에 남긴다.
 */
@RestController
@RequestMapping("/api/inquiries/manage")
public class EgovInquiryManageController {

    /** 문의관리 화면 경로 (cmn_program.program_url). 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/inquiry";

    private final EgovInquiryService inquiryService;

    public EgovInquiryManageController(EgovInquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    /** 문의 목록 (한 쪽씩). keyword 는 제목·이름·아이디의 일부. */
    @GetMapping
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<InquiryListResponse> list(
            @RequestParam(required = false) String prcsSttsCd,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PrvcAccessContext.counted(inquiryService.selectInquiryListForAdmin(
                new InquirySearchRequest(prcsSttsCd, keyword, page, size)));
    }

    @GetMapping("/{inqryId}")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public InquiryResponse detail(@PathVariable Long inqryId) {
        return recorded(inquiryService.selectInquiryForAdmin(inqryId));
    }

    @GetMapping("/{inqryId}/image")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public ResponseEntity<byte[]> image(@PathVariable Long inqryId) {
        StoredImage image = inquiryService.selectInquiryImageForAdmin(inqryId);
        recorded(inquiryService.selectInquiryForAdmin(inqryId));
        return InquiryImageResponse.of(image);
    }

    /** 답변을 쓰거나 고친다. */
    @PutMapping("/{inqryId}/answer")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_INQUIRY, type = WorkHistCode.TYPE_UPDATE,
            work = "문의 답변")
    public InquiryResponse answer(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long adminUserId,
            @PathVariable Long inqryId,
            @Valid @RequestBody InquiryAnswerRequest request) {
        return recorded(inquiryService.updateAnswer(adminUserId, inqryId, request));
    }

    /** 누구의 문의였는지 개인정보 접속이력에 알려 준다. */
    private static InquiryResponse recorded(InquiryResponse inquiry) {
        PrvcAccessContext.record(1,
                Collections.singletonList(PrvcSubject.label(inquiry.userNm(), inquiry.loginId())));
        return inquiry;
    }
}
