package com.ldh.backend.cmn.menu.service;

import java.util.List;

import com.ldh.backend.cmn.menu.dto.MenuRequest;
import com.ldh.backend.cmn.menu.dto.MenuResponse;

/** 메뉴 관리 서비스 인터페이스. */
public interface EgovMenuService {

    /** 전체 메뉴 트리 (관리 화면용. 미사용 메뉴도 포함). */
    List<MenuResponse> selectMenuTree();

    /** 로그인한 사용자의 권한으로 볼 수 있는 메뉴 트리 (사이드바용). */
    List<MenuResponse> selectMyMenuTree(Long userId);

    MenuResponse selectMenu(Long menuId);

    MenuResponse insertMenu(MenuRequest request);

    MenuResponse updateMenu(Long menuId, MenuRequest request);

    /** 메뉴 삭제. 하위 메뉴가 있으면 거부한다. 권한 매핑은 함께 지운다. */
    void deleteMenu(Long menuId);
}
