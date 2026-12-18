package com.ldh.backend.cmn.authority.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.authority.dao.AuthorityDAO;
import com.ldh.backend.cmn.authority.dto.AuthorityResponse;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.menu.dao.MenuDAO;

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
        // 지우고 다시 넣는 방식으로 전달받은 목록과 똑같이 맞춘다.
        authorityDAO.deleteMenus(authCd);
        if (!menuIds.isEmpty()) {
            authorityDAO.insertMenus(authCd, menuIds.stream().distinct().toList());
        }
        leaveaTrace("menu authority updated: authCd=" + authCd + ", count=" + menuIds.size());
    }

    private void checkAuthorityExists(String authCd) {
        if (authorityDAO.countByCd(authCd) == 0) {
            throw new NotFoundException("권한을 찾을 수 없습니다. (authCd=" + authCd + ")");
        }
    }
}
