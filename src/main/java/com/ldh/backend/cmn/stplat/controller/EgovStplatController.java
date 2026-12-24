package com.ldh.backend.cmn.stplat.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessHistSearchRequest;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.stplat.dto.StplatAgreRequest;
import com.ldh.backend.cmn.stplat.dto.StplatAgreResponse;
import com.ldh.backend.cmn.stplat.dto.StplatAgreSearchRequest;
import com.ldh.backend.cmn.stplat.dto.StplatContentResponse;
import com.ldh.backend.cmn.stplat.dto.StplatRequest;
import com.ldh.backend.cmn.stplat.dto.StplatResponse;
import com.ldh.backend.cmn.stplat.dto.StplatUseRequest;
import com.ldh.backend.cmn.stplat.service.EgovStplatService;
import com.ldh.backend.cmn.util.ClientIpUtil;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 약관 API.
 * current 는 로그인 전에, pending 과 agree 는 로그인한 모두가 쓴다. 나머지는 관리자 전용이다 (WebMvcConfig).
 */
@RestController
@RequestMapping("/api/stplats")
public class EgovStplatController {

    /** 약관관리 화면 경로 (cmn_program.program_url). */
    private static final String PAGE_URL = "/system/stplat";
    /** 로그인한 뒤 나오는 동의 화면. 메뉴에 없는 공통 화면이라 PageNameResolver 에 이름이 있다. */
    private static final String AGREE_PAGE_URL = "/stplat-agree";

    private final EgovStplatService stplatService;

    public EgovStplatController(EgovStplatService stplatService) {
        this.stplatService = stplatService;
    }

    /** 회원가입할 때 동의받을 약관. 로그인 전에 쓰므로 열어 둔 경로다. */
    @GetMapping("/current")
    public List<StplatContentResponse> current() {
        return stplatService.selectCurrentList();
    }

    /** 내가 지금 동의해야 할 약관. 없으면 빈 목록이다. */
    @GetMapping("/pending")
    public List<StplatContentResponse> pending(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return stplatService.selectPendingList(userId);
    }

    @PostMapping("/agree")
    @WorkHist(pageUrl = AGREE_PAGE_URL, info = WorkHistCode.INFO_STPLAT, type = WorkHistCode.TYPE_CREATE,
            work = "약관 동의")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void agree(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestBody StplatAgreRequest request, HttpServletRequest httpRequest) {
        stplatService.insertPendingAgre(userId, request.agreedStplatIds(), ClientIpUtil.resolve(httpRequest));
    }

    /** 모든 약관의 모든 버전. */
    @GetMapping
    public List<StplatResponse> list() {
        return stplatService.selectStplatList();
    }

    @GetMapping("/{stplatId}")
    public StplatContentResponse detail(@PathVariable Long stplatId) {
        return stplatService.selectStplat(stplatId);
    }

    /** 새 약관을 등록한다. frstStplatId 를 주면 그 약관의 새 버전을 등록한다. */
    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_STPLAT, type = WorkHistCode.TYPE_CREATE,
            work = "약관 등록")
    @ResponseStatus(HttpStatus.CREATED)
    public StplatContentResponse create(@Valid @RequestBody StplatRequest request) {
        return stplatService.insertStplat(request);
    }

    @PutMapping("/{stplatId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_STPLAT, type = WorkHistCode.TYPE_UPDATE,
            work = "약관 수정")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long stplatId, @Valid @RequestBody StplatRequest request) {
        stplatService.updateStplat(stplatId, request);
    }

    @PutMapping("/{stplatId}/use")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_STPLAT, type = WorkHistCode.TYPE_UPDATE,
            work = "약관 사용여부 변경")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateUse(@PathVariable Long stplatId, @Valid @RequestBody StplatUseRequest request) {
        stplatService.updateUseYn(stplatId, request.useYn());
    }

    @DeleteMapping("/{stplatId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_STPLAT, type = WorkHistCode.TYPE_DELETE,
            work = "약관 삭제")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long stplatId) {
        stplatService.deleteStplat(stplatId);
    }

    /** 동의 이력 (한 쪽씩). stplatId 는 약관의 첫 버전 번호이고, 그 약관의 모든 버전을 찾는다. */
    @GetMapping("/agrees")
    @PrvcAccess(pageUrl = PAGE_URL, type = AccessHistCode.PRCS_READ)
    public AccessHistPageResponse<StplatAgreResponse> agreList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDe,
            @RequestParam(required = false) Long stplatId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return PrvcAccessContext.counted(stplatService.selectAgreList(new StplatAgreSearchRequest(
                new AccessHistSearchRequest(fromDe, toDe, null, null, page, size), stplatId, keyword)));
    }
}
