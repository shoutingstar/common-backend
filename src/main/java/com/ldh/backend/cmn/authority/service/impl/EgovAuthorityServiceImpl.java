package com.ldh.backend.cmn.authority.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.authority.dao.AuthorityDAO;
import com.ldh.backend.cmn.authority.dto.AuthorityResponse;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.authority.vo.AuthorityVO;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.menu.dao.MenuDAO;
import com.ldh.backend.cmn.menu.vo.MenuVO;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 권한 관리 비즈니스 로직. */
@Service("authorityService")
@Transactional(readOnly = true)
public class EgovAuthorityServiceImpl extends EgovAbstractServiceImpl implements EgovAuthorityService {

    private final AuthorityDAO authorityDAO;
    private final MenuDAO menuDAO;

    public EgovAuthorityServiceImpl(AuthorityDAO authorityDAO, MenuDAO menuDAO) {
        this.authorityDAO = authorityDAO;
        this.menuDAO = menuDAO;
    }

    @Override
    public List<AuthorityResponse> selectAuthorityList() {
        return authorityDAO.selectAll().stream().map(AuthorityResponse::from).toList();
    }

    @Override
    public List<Long> selectMenuIds(String authCd) {
        checkAuthorityExists(authCd);
        return authorityDAO.selectMenuIds(authCd);
    }

    @Override
    @Transactional
    public void updateMenuIds(String authCd, List<Long> menuIds) {
        checkAuthorityExists(authCd);
        for (Long menuId : menuIds) {
            menuDAO.selectById(menuId)
                    .orElseThrow(() -> new NotFoundException("메뉴를 찾을 수 없습니다. (menuId=" + menuId + ")"));
        }
        WorkHistContext.detail(menuChanges(authCd, authorityDAO.selectMenuIds(authCd), menuIds));

        // 지우고 다시 넣는 방식으로 전달받은 목록과 똑같이 맞춘다.
        authorityDAO.deleteMenus(authCd);
        if (!menuIds.isEmpty()) {
            authorityDAO.insertMenus(authCd, menuIds.stream().distinct().toList());
        }
        leaveaTrace("menu authority updated: authCd=" + authCd + ", count=" + menuIds.size());
    }

    /** '일반사용자(USER) - 추가: 부서관리 / 해제: 없음'. 업무 이력에 적는다. */
    private String menuChanges(String authCd, List<Long> before, List<Long> after) {
        String authNm = authorityDAO.selectAll().stream()
                .filter(authority -> authCd.equals(authority.getAuthCd()))
                .map(AuthorityVO::getAuthNm)
                .findFirst().orElse(authCd);
        return WorkHistContext.label(authNm, authCd)
                + " - 추가: " + menuNames(after, before) + " / 해제: " + menuNames(before, after);
    }

    /** ids 에는 있고 except 에는 없는 메뉴의 이름. */
    private String menuNames(List<Long> ids, List<Long> except) {
        String names = menuDAO.selectAll().stream()
                .filter(menu -> ids.contains(menu.getMenuId()) && !except.contains(menu.getMenuId()))
                .map(MenuVO::getMenuNm)
                .collect(Collectors.joining(", "));
        return names.isEmpty() ? "없음" : names;
    }

    private void checkAuthorityExists(String authCd) {
        if (authorityDAO.countByCd(authCd) == 0) {
            throw new NotFoundException("권한을 찾을 수 없습니다. (authCd=" + authCd + ")");
        }
    }
}
