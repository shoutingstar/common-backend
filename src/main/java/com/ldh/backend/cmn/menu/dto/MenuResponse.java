package com.ldh.backend.cmn.menu.dto;

import java.util.List;

import com.ldh.backend.cmn.menu.vo.MenuVO;

/**
 * 메뉴 응답. children 을 담고 있어 트리로 내려보낼 수 있다.
 * 사이드바와 메뉴관리 화면이 같은 모양을 쓴다.
 */
public record MenuResponse(
        Long menuId,
        Long upperMenuId,
        Long programId,
        String menuNm,
        String menuDc,
        int menuOrdr,
        String useYn,
        String programNm,
        String programUrl,
        List<MenuResponse> children) {

    public static MenuResponse from(MenuVO menu, List<MenuResponse> children) {
        return new MenuResponse(
                menu.getMenuId(),
                menu.getUpperMenuId(),
                menu.getProgramId(),
                menu.getMenuNm(),
                menu.getMenuDc(),
                menu.getMenuOrdr(),
                menu.getUseYn(),
                menu.getProgramNm(),
                menu.getProgramUrl(),
                children);
    }
}
