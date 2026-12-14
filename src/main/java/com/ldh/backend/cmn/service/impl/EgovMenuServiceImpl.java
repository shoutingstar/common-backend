package com.ldh.backend.cmn.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.dto.MenuRequest;
import com.ldh.backend.cmn.dto.MenuResponse;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.mapper.AuthorityMapper;
import com.ldh.backend.cmn.mapper.MenuMapper;
import com.ldh.backend.cmn.mapper.ProgramMapper;
import com.ldh.backend.cmn.mapper.UserMapper;
import com.ldh.backend.cmn.service.EgovMenuService;
import com.ldh.backend.cmn.vo.MenuVO;
import com.ldh.backend.cmn.vo.UserVO;

/**
 * 메뉴 관리 비즈니스 로직.
 * 메뉴는 상위 메뉴를 가리키는 자기참조 구조라, 조회한 목록을 트리로 조립해서 내려보낸다.
 */
@Service("menuService")
@Transactional(readOnly = true)
public class EgovMenuServiceImpl extends EgovAbstractServiceImpl implements EgovMenuService {

    private final MenuMapper menuMapper;
    private final ProgramMapper programMapper;
    private final AuthorityMapper authorityMapper;
    private final UserMapper userMapper;

    public EgovMenuServiceImpl(MenuMapper menuMapper, ProgramMapper programMapper,
            AuthorityMapper authorityMapper, UserMapper userMapper) {
        this.menuMapper = menuMapper;
        this.programMapper = programMapper;
        this.authorityMapper = authorityMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<MenuResponse> selectMenuTree() {
        return toTree(menuMapper.selectAll());
    }

    @Override
    public List<MenuResponse> selectMyMenuTree(Long userId) {
        UserVO user = userMapper.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        if (user.getAuthCd() == null) {
            return List.of();
        }
        return toTree(menuMapper.selectByAuthCd(user.getAuthCd()));
    }

    @Override
    public MenuResponse selectMenu(Long menuId) {
        return MenuResponse.from(getMenuOrThrow(menuId), List.of());
    }

    @Override
    @Transactional
    public MenuResponse insertMenu(MenuRequest request) {
        validate(null, request);

        MenuVO menu = new MenuVO();
        apply(menu, request);
        menuMapper.insert(menu);
        leaveaTrace("menu inserted: menuId=" + menu.getMenuId());
        return MenuResponse.from(getMenuOrThrow(menu.getMenuId()), List.of());
    }

    @Override
    @Transactional
    public MenuResponse updateMenu(Long menuId, MenuRequest request) {
        getMenuOrThrow(menuId);
        validate(menuId, request);

        MenuVO menu = new MenuVO();
        menu.setMenuId(menuId);
        apply(menu, request);
        menuMapper.update(menu);
        leaveaTrace("menu updated: menuId=" + menuId);
        return MenuResponse.from(getMenuOrThrow(menuId), List.of());
    }

    @Override
    @Transactional
    public void deleteMenu(Long menuId) {
        getMenuOrThrow(menuId);
        if (menuMapper.countChildren(menuId) > 0) {
            throw new DuplicateException("하위 메뉴가 있어 삭제할 수 없습니다. 하위 메뉴를 먼저 정리하세요.");
        }
        // 권한 매핑을 먼저 지워야 외래키에 걸리지 않는다.
        authorityMapper.deleteMenusByMenuId(menuId);
        menuMapper.delete(menuId);
        leaveaTrace("menu deleted: menuId=" + menuId);
    }

    /** 상위 메뉴와 프로그램이 실제로 있는지, 자기 자신을 상위로 두지 않는지 확인한다. */
    private void validate(Long menuId, MenuRequest request) {
        Long upperMenuId = request.upperMenuId();
        if (upperMenuId != null) {
            if (upperMenuId.equals(menuId)) {
                throw new DuplicateException("자기 자신을 상위 메뉴로 지정할 수 없습니다.");
            }
            menuMapper.selectById(upperMenuId)
                    .orElseThrow(() -> new NotFoundException("상위 메뉴를 찾을 수 없습니다."));
            if (menuId != null && isDescendant(menuId, upperMenuId)) {
                throw new DuplicateException("하위 메뉴를 상위 메뉴로 지정할 수 없습니다.");
            }
        }
        if (request.programId() != null) {
            programMapper.selectById(request.programId())
                    .orElseThrow(() -> new NotFoundException("프로그램을 찾을 수 없습니다."));
        }
    }

    /** candidate 가 menuId 의 하위(자손)인지 확인한다. 순환 참조를 막는다. */
    private boolean isDescendant(Long menuId, Long candidate) {
        Map<Long, Long> upperOf = new LinkedHashMap<>();
        for (MenuVO menu : menuMapper.selectAll()) {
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
        return menuMapper.selectById(menuId)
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
