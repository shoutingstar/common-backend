package com.ldh.backend.cmn.menu.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ldh.backend.cmn.menu.dto.MenuRequest;
import com.ldh.backend.cmn.menu.dto.MenuResponse;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.menu.service.EgovMenuService;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.validation.Valid;

/**
 * 메뉴 API.
 * /my 를 뺀 나머지는 WebMvcConfig 에서 관리자 권한을 요구한다.
 */
@RestController
@RequestMapping("/api/menus")
public class EgovMenuController {

    /** 메뉴관리 화면 경로 (cmn_program.program_url). 업무 이력에 메뉴 이름으로 남는다. */
    private static final String PAGE_URL = "/system/menu";

    private final EgovMenuService menuService;

    public EgovMenuController(EgovMenuService menuService) {
        this.menuService = menuService;
    }

    /** 사이드바용. 로그인한 사용자의 권한으로 볼 수 있는 메뉴 트리. */
    @GetMapping("/my")
    public List<MenuResponse> myMenus(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return menuService.selectMyMenuTree(userId);
    }

    /** 관리 화면용. 미사용 메뉴까지 포함한 전체 트리. */
    @GetMapping
    public List<MenuResponse> menus() {
        return menuService.selectMenuTree();
    }

    @GetMapping("/{menuId}")
    public MenuResponse menu(@PathVariable Long menuId) {
        return menuService.selectMenu(menuId);
    }

    @PostMapping
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_MENU, type = WorkHistCode.TYPE_CREATE,
            work = "메뉴 등록")
    public ResponseEntity<MenuResponse> create(@Valid @RequestBody MenuRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.insertMenu(request));
    }

    @PutMapping("/{menuId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_MENU, type = WorkHistCode.TYPE_UPDATE,
            work = "메뉴 수정")
    public MenuResponse update(@PathVariable Long menuId, @Valid @RequestBody MenuRequest request) {
        return menuService.updateMenu(menuId, request);
    }

    @DeleteMapping("/{menuId}")
    @WorkHist(pageUrl = PAGE_URL, info = WorkHistCode.INFO_MENU, type = WorkHistCode.TYPE_DELETE,
            work = "메뉴 삭제")
    public ResponseEntity<Void> delete(@PathVariable Long menuId) {
        menuService.deleteMenu(menuId);
        return ResponseEntity.noContent().build();
    }
}
