package com.ldh.backend.cmn.inquiry.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.inquiry.dto.InquiryListResponse;
import com.ldh.backend.cmn.inquiry.dto.InquiryRequest;
import com.ldh.backend.cmn.inquiry.dto.InquiryResponse;
import com.ldh.backend.cmn.inquiry.dto.InquirySearchRequest;
import com.ldh.backend.cmn.inquiry.service.EgovInquiryService;
import com.ldh.backend.cmn.inquiry.util.InquiryImageResponse;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 내 문의 API. 로그인한 사용자라면 누구나 쓴다.
 * 대상은 언제나 토큰에서 꺼낸 본인의 문의다. 관리자도 여기서는 자기 문의만 본다.
 * 등록과 수정은 값(inquiry, JSON)과 이미지(file)를 함께 받는 multipart 요청이다.
 */
@RestController
@RequestMapping("/api/inquiries")
public class EgovInquiryController {

    /** 문의하기 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/inquiry";

    private final EgovInquiryService inquiryService;

    public EgovInquiryController(EgovInquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @GetMapping
    public AccessHistPageResponse<InquiryListResponse> myList(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return inquiryService.selectMyInquiryList(userId, new InquirySearchRequest(null, null, page, size));
    }

    @GetMapping("/{inqryId}")
    public InquiryResponse detail(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long inqryId) {
        return inquiryService.selectMyInquiry(userId, inqryId);
    }

    @GetMapping("/{inqryId}/image")
    public ResponseEntity<byte[]> image(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long inqryId) {
        return InquiryImageResponse.of(inquiryService.selectMyInquiryImage(userId, inqryId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_INQUIRY, type = WorkHistCode.TYPE_CREATE,
            work = "문의 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public InquiryResponse create(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestPart("inquiry") InquiryRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return inquiryService.insertInquiry(userId, request, file);
    }

    /** 답변이 달리기 전에만 된다. 이미지를 함께 보내지 않으면 쓰던 이미지를 그대로 둔다. */
    @PutMapping(value = "/{inqryId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_INQUIRY, type = WorkHistCode.TYPE_UPDATE,
            work = "문의 수정")
    public InquiryResponse update(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long inqryId,
            @Valid @RequestPart("inquiry") InquiryRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return inquiryService.updateInquiry(userId, inqryId, request, file);
    }

    /** 답변이 달리기 전에만 된다. */
    @DeleteMapping("/{inqryId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_INQUIRY, type = WorkHistCode.TYPE_DELETE,
            work = "문의 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long inqryId) {
        inquiryService.deleteInquiry(userId, inqryId);
    }
}
