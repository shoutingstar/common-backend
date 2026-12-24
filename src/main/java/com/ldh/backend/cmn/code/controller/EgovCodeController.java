package com.ldh.backend.cmn.code.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.code.dto.CodeDetailRequest;
import com.ldh.backend.cmn.code.dto.CodeDetailResponse;
import com.ldh.backend.cmn.code.dto.CodeNameResponse;
import com.ldh.backend.cmn.code.dto.CodeRequest;
import com.ldh.backend.cmn.code.dto.CodeResponse;
import com.ldh.backend.cmn.code.service.EgovCodeService;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 공통코드관리 API.
 * 이름 조회(names)만 로그인한 모두에게 열려 있고 나머지는 관리자 전용이다 (WebMvcConfig 의 adminInterceptor).
 */
@RestController
@RequestMapping("/api/codes")
public class EgovCodeController {

    /** 공통코드관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/code";

    private final EgovCodeService codeService;

    public EgovCodeController(EgovCodeService codeService) {
        this.codeService = codeService;
    }

    @GetMapping
    public List<CodeResponse> list() {
        return codeService.selectCodeList();
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_CODE, type = WorkHistCode.TYPE_CREATE,
            work = "공통코드 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public CodeResponse create(@Valid @RequestBody CodeRequest request) {
        return codeService.insertCode(request);
    }

    @PutMapping("/{codeId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_CODE, type = WorkHistCode.TYPE_UPDATE,
            work = "공통코드 수정")
    public CodeResponse update(@PathVariable String codeId, @Valid @RequestBody CodeRequest request) {
        return codeService.updateCode(codeId, request);
    }

    @DeleteMapping("/{codeId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_CODE, type = WorkHistCode.TYPE_DELETE,
            work = "공통코드 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String codeId) {
        codeService.deleteCode(codeId);
    }

    /** 선택란에 늘어놓을 이름들. 로그인한 사용자라면 누구나 부른다. */
    @GetMapping("/{codeId}/names")
    public List<CodeNameResponse> names(@PathVariable String codeId) {
        return codeService.selectCodeNames(codeId);
    }

    @GetMapping("/{codeId}/details")
    public List<CodeDetailResponse> detailList(@PathVariable String codeId) {
        return codeService.selectDetailList(codeId);
    }

    @PostMapping("/{codeId}/details")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_CODE, type = WorkHistCode.TYPE_CREATE,
            work = "상세코드 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public CodeDetailResponse createDetail(@PathVariable String codeId,
            @Valid @RequestBody CodeDetailRequest request) {
        return codeService.insertDetail(codeId, request);
    }

    @PutMapping("/{codeId}/details/{dtlCd}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_CODE, type = WorkHistCode.TYPE_UPDATE,
            work = "상세코드 수정")
    public CodeDetailResponse updateDetail(@PathVariable String codeId, @PathVariable String dtlCd,
            @Valid @RequestBody CodeDetailRequest request) {
        return codeService.updateDetail(codeId, dtlCd, request);
    }

    @DeleteMapping("/{codeId}/details/{dtlCd}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_CODE, type = WorkHistCode.TYPE_DELETE,
            work = "상세코드 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDetail(@PathVariable String codeId, @PathVariable String dtlCd) {
        codeService.deleteDetail(codeId, dtlCd);
    }
}
