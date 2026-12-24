package com.ldh.backend.cmn.menu.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ldh.backend.cmn.menu.dao.MenuDAO;
import com.ldh.backend.cmn.menu.vo.MenuVO;
import com.ldh.backend.cmn.program.dao.ProgramDAO;
import com.ldh.backend.cmn.program.vo.ProgramVO;

/**
 * 화면 경로로 메뉴 경로와 페이지명을 찾는다.
 * 접속이력과 업무이력이 함께 쓴다. 메뉴관리에 등록된 이름을 쓰므로, 메뉴 이름을 바꾸면 그 뒤의 기록부터 새 이름으로 남는다.
 */
@Component
public class PageNameResolver {

    /** 프로그램으로 등록하지 않는 공통 화면. */
    private static final Map<String, String> COMMON_PAGES = Map.of("/", "홈", "/mypage", "마이페이지",
            "/stplat-agree", "약관 동의");

    private static final String MENU_SEPARATOR = " > ";
    private static final int MENU_NM_MAX_LENGTH = 300;

    private final MenuDAO menuDAO;
    private final ProgramDAO programDAO;

    public PageNameResolver(MenuDAO menuDAO, ProgramDAO programDAO) {
        this.menuDAO = menuDAO;
        this.programDAO = programDAO;
    }

    /**
     * @param menuNm 상위 메뉴부터 이은 경로 ("시스템관리 > 부서관리"). 메뉴에 없는 화면이면 null
     * @param pageNm 프로그램명. 등록되지 않은 화면이면 경로를 그대로 쓴다
     */
    public record PageName(String menuNm, String pageNm) {
    }

    public PageName resolve(String pageUrl) {
        String url = normalize(pageUrl);

        List<MenuVO> menus = menuDAO.selectAll();
        MenuVO menu = menus.stream()
                .filter(m -> url.equals(normalize(m.getProgramUrl())))
                .findFirst().orElse(null);
        if (menu != null) {
            return new PageName(menuPath(menu, menus), menu.getProgramNm());
        }

        String pageNm = programDAO.selectAll().stream()
                .filter(p -> url.equals(normalize(p.getProgramUrl())))
                .map(ProgramVO::getProgramNm)
                .findFirst()
                .orElseGet(() -> COMMON_PAGES.getOrDefault(url, pageUrl));
        return new PageName(null, pageNm);
    }

    private String menuPath(MenuVO menu, List<MenuVO> menus) {
        Map<Long, MenuVO> byId = menus.stream()
                .collect(Collectors.toMap(MenuVO::getMenuId, Function.identity()));

        Deque<String> names = new ArrayDeque<>();
        // 데이터가 잘못되어 상위 메뉴가 돌고 돌더라도 메뉴 수만큼만 올라가고 멈춘다.
        MenuVO current = menu;
        for (int i = 0; current != null && i < menus.size(); i++) {
            names.addFirst(current.getMenuNm());
            current = current.getUpperMenuId() == null ? null : byId.get(current.getUpperMenuId());
        }
        String path = String.join(MENU_SEPARATOR, names);
        return path.length() <= MENU_NM_MAX_LENGTH ? path : path.substring(0, MENU_NM_MAX_LENGTH);
    }

    /** 라우터가 같은 화면으로 보는 것(대소문자, 끝의 /)은 같은 경로로 본다. */
    private static String normalize(String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.replaceAll("/+$", "");
        return trimmed.isEmpty() ? "/" : trimmed.toLowerCase();
    }
}
