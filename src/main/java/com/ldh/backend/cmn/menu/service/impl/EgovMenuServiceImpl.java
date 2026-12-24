package com.ldh.backend.cmn.menu.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.menu.dto.MenuRequest;
import com.ldh.backend.cmn.menu.dto.MenuResponse;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.authority.dao.AuthorityDAO;
import com.ldh.backend.cmn.menu.dao.MenuDAO;
import com.ldh.backend.cmn.program.dao.ProgramDAO;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.menu.service.EgovMenuService;
import com.ldh.backend.cmn.menu.vo.MenuVO;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/**
 * 메뉴 관리 비즈니스 로직.
 * 메뉴는 상위 메뉴를 가리키는 자기참조 구조라, 조회한 목록을 트리로 조립해서 내려보낸다.
 */
@Service("menuService")
@Transactional(readOnly = true)
public class EgovMenuServiceImpl extends EgovAbstractServiceImpl implements EgovMenuService {

    private final MenuDAO menuDAO;
    private final ProgramDAO programDAO;
    private final AuthorityDAO authorityDAO;
    private final UserDAO userDAO;

    public EgovMenuServiceImpl(MenuDAO menuDAO, ProgramDAO programDAO,
            AuthorityDAO authorityDAO, UserDAO userDAO) {
        this.menuDAO = menuDAO;
        this.programDAO = programDAO;
        this.authorityDAO = authorityDAO;
        this.userDAO = userDAO;
    }

    @Override
    public List<MenuResponse> selectMenuTree() {
        return toTree(menuDAO.selectAll());
    }

    @Override
    public List<MenuResponse> selectMyMenuTree(Long userId) {
        UserVO user = userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        if (user.getAuthCd() == null) {
            return List.of();
        }
        return toTree(menuDAO.selectByAuthCd(user.getAuthCd()));
    }

    @Override
    public MenuResponse selectMenu(Long menuId) {
        return MenuResponse.from(getMenuOrThrow(menuId), List.of());
    }

    @Override
    @Transactional
    public MenuResponse insertMenu(MenuRequest request) {
        WorkHistContext.detail(request.menuNm());
        validate(null, request);

        MenuVO menu = new MenuVO();
        apply(menu, request);
        menuDAO.insert(menu);
        leaveaTrace("menu inserted: menuId=" + menu.getMenuId());
        return MenuResponse.from(getMenuOrThrow(menu.getMenuId()), List.of());
    }

    @Override
    @Transactional
    public MenuResponse updateMenu(Long menuId, MenuRequest request) {
        MenuVO stored = getMenuOrThrow(menuId);
        WorkHistContext.detail(WorkHistContext.change(stored.getMenuNm(), request.menuNm()));
        validate(menuId, request);

        MenuVO menu = new MenuVO();
        menu.setMenuId(menuId);
        apply(menu, request);
        menuDAO.update(menu);
        leaveaTrace("menu updated: menuId=" + menuId);
        return MenuResponse.from(getMenuOrThrow(menuId), List.of());
    }

    @Override
    @Transactional
    public void deleteMenu(Long menuId) {
        WorkHistContext.detail(getMenuOrThrow(menuId).getMenuNm());
        if (menuDAO.countChildren(menuId) > 0) {
            throw new DuplicateException("하위 메뉴가 있어 삭제할 수 없습니다. 하위 메뉴를 먼저 정리하세요.");
        }
        // 권한 매핑을 먼저 지워야 외래키에 걸리지 않는다.
        authorityDAO.deleteMenusByMenuId(menuId);
        menuDAO.delete(menuId);
        leaveaTrace("menu deleted: menuId=" + menuId);
    }

    /** 상위 메뉴와 프로그램이 실제로 있는지, 자기 자신을 상위로 두지 않는지 확인한다. */
    private void validate(Long menuId, MenuRequest request) {
        Long upperMenuId = request.upperMenuId();
        if (upperMenuId != null) {
            if (upperMenuId.equals(menuId)) {
                throw new DuplicateException("자기 자신을 상위 메뉴로 지정할 수 없습니다.");
            }
            menuDAO.selectById(upperMenuId)
                    .orElseThrow(() -> new NotFoundException("상위 메뉴를 찾을 수 없습니다."));
            if (menuId != null && isDescendant(menuId, upperMenuId)) {
                throw new DuplicateException("하위 메뉴를 상위 메뉴로 지정할 수 없습니다.");
            }
        }
        if (request.programId() != null) {
            programDAO.selectById(request.programId())
                    .orElseThrow(() -> new NotFoundException("프로그램을 찾을 수 없습니다."));
        }
    }

    /** candidate 가 menuId 의 하위(자손)인지 확인한다. 순환 참조를 막는다. */
    private boolean isDescendant(Long menuId, Long candidate) {
        Map<Long, Long> upperOf = new LinkedHashMap<>();
        for (MenuVO menu : menuDAO.selectAll()) {
            upperOf.put(menu.getMenuId(), menu.getUpperMenuId());
        }
        Long cursor = upperOf.get(candidate);
        int guard = 0;
        while (cursor != null && guard++ < upperOf.size() + 1) {
            if (cursor.equals(menuId)) {
                return true;
            }
            cursor = upperOf.get(cursor);
        }
        return false;
    }

    private void apply(MenuVO menu, MenuRequest request) {
        menu.setUpperMenuId(request.upperMenuId());
        menu.setProgramId(request.programId());
        menu.setMenuNm(request.menuNm());
        menu.setMenuOrdr(request.menuOrdrOrDefault());
        menu.setMenuDc(request.menuDc());
        menu.setUseYn(request.useYnOrDefault());
    }

    private MenuVO getMenuOrThrow(Long menuId) {
        return menuDAO.selectById(menuId)
                .orElseThrow(() -> new NotFoundException("메뉴를 찾을 수 없습니다."));
    }

    /**
     * 평면 목록을 트리로 조립한다.
     * 상위 메뉴가 목록에 없는 경우(권한이 하위 메뉴에만 걸린 경우)에는 최상위로 올려 보여 준다.
     */
    private List<MenuResponse> toTree(List<MenuVO> menus) {
        Map<Long, List<MenuVO>> childrenOf = new LinkedHashMap<>();
        List<MenuVO> roots = new ArrayList<>();

        for (MenuVO menu : menus) {
            Long upperId = menu.getUpperMenuId();
            boolean upperInList = upperId != null
                    && menus.stream().anyMatch(m -> upperId.equals(m.getMenuId()));
            if (upperInList) {
                childrenOf.computeIfAbsent(upperId, key -> new ArrayList<>()).add(menu);
            } else {
                roots.add(menu);
            }
        }
        return build(roots, childrenOf);
    }

    private List<MenuResponse> build(List<MenuVO> menus, Map<Long, List<MenuVO>> childrenOf) {
        List<MenuResponse> result = new ArrayList<>();
        for (MenuVO menu : menus) {
            List<MenuVO> children = childrenOf.getOrDefault(menu.getMenuId(), List.of());
            result.add(MenuResponse.from(menu, build(children, childrenOf)));
        }
        return result;
    }
}
