package com.ldh.backend.cmn.authority.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.authority.dto.AuthorityResponse;
import com.ldh.backend.cmn.authority.dto.MenuAuthorityRequest;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

/** 권한 API. 관리자 전용. */
@RestController
@RequestMapping("/api/authorities")
public class EgovAuthorityController {

    /** 권한을 다루는 메뉴관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/menu";

    private final EgovAuthorityService authorityService;

    public EgovAuthorityController(EgovAuthorityService authorityService) {
        this.authorityService = authorityService;
    }

    @GetMapping
    public List<AuthorityResponse> authorities() {
        return authorityService.selectAuthorityList();
    }

    /** 권한에 매핑된 메뉴 일련번호 목록. */
    @GetMapping("/{authCd}/menus")
    public List<Long> menuIds(@PathVariable String authCd) {
        return authorityService.selectMenuIds(authCd);
    }

    /** 권한의 메뉴 매핑을 전달한 목록으로 통째로 교체한다. */
    @PutMapping("/{authCd}/menus")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_AUTHORITY, type = WorkHistCode.TYPE_UPDATE,
            work = "권한별 메뉴 변경")
    public List<Long> updateMenuIds(@PathVariable String authCd, @RequestBody MenuAuthorityRequest request) {
        authorityService.updateMenuIds(authCd, request.menuIdsOrEmpty());
        return authorityService.selectMenuIds(authCd);
    }
}
