package com.ldh.backend.cmn.bbs.controller;

import java.util.List;

import org.springframework.core.io.Resource;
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
import com.ldh.backend.cmn.bbs.dto.BbsListResponse;
import com.ldh.backend.cmn.bbs.dto.BbsRequest;
import com.ldh.backend.cmn.bbs.dto.BbsResponse;
import com.ldh.backend.cmn.bbs.dto.BbsSearchRequest;
import com.ldh.backend.cmn.bbs.service.EgovBbsService;
import com.ldh.backend.cmn.bbs.util.BbsCode;
import com.ldh.backend.cmn.bbs.util.BbsFileResponse;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 자유게시판 API. 로그인한 사용자라면 누구나 읽고 쓴다.
 * 고치는 것은 쓴 사람만, 지우는 것은 쓴 사람과 관리자가 한다.
 * 등록과 수정은 값(bbs, JSON)과 첨부파일(files)을 함께 받는 multipart 요청이다.
 */
@RestController
@RequestMapping("/api/boards")
public class EgovBoardController {

    /** 자유게시판 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/board";

    private final EgovBbsService bbsService;

    public EgovBoardController(EgovBbsService bbsService) {
        this.bbsService = bbsService;
    }

    /** 글 목록 (한 쪽씩). keyword 는 제목·내용·작성자 이름의 일부. */
    @GetMapping
    public AccessHistPageResponse<BbsListResponse> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return bbsService.selectBbsList(BbsCode.SE_FREE, new BbsSearchRequest(keyword, null, page, size));
    }

    /** 글을 열어 본다. 조회수가 하나 오른다. */
    @GetMapping("/{bbsId}")
    public BbsResponse detail(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long bbsId) {
        return bbsService.selectBbs(BbsCode.SE_FREE, userId, bbsId);
    }

    @GetMapping("/{bbsId}/files/{fileId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BBS, type = WorkHistCode.TYPE_DOWNLOAD,
            work = "자유게시판 첨부파일 다운로드")
    public ResponseEntity<Resource> file(@PathVariable Long bbsId, @PathVariable Long fileId) {
        return BbsFileResponse.of(bbsService.selectBbsFile(BbsCode.SE_FREE, bbsId, fileId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BBS, type = WorkHistCode.TYPE_CREATE,
            work = "자유게시판 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public BbsResponse create(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestPart("bbs") BbsRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return bbsService.insertBbs(BbsCode.SE_FREE, userId, request, files);
    }

    /** 보내온 파일은 더하고, removeFileIds 에 든 파일은 뗀다. 나머지는 그대로 둔다. */
    @PutMapping(value = "/{bbsId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BBS, type = WorkHistCode.TYPE_UPDATE,
            work = "자유게시판 수정")
    public BbsResponse update(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long bbsId,
            @Valid @RequestPart("bbs") BbsRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return bbsService.updateBbs(BbsCode.SE_FREE, userId, bbsId, request, files);
    }

    @DeleteMapping("/{bbsId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_BBS, type = WorkHistCode.TYPE_DELETE,
            work = "자유게시판 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @PathVariable Long bbsId) {
        bbsService.deleteBbs(BbsCode.SE_FREE, userId, bbsId);
    }
}
