package com.ldh.backend.cmn.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.dto.AuthorityResponse;
import com.ldh.backend.cmn.dto.UserResponse;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.mapper.AuthorityMapper;
import com.ldh.backend.cmn.mapper.MenuMapper;
import com.ldh.backend.cmn.mapper.UserMapper;
import com.ldh.backend.cmn.service.EgovAuthorityService;
import com.ldh.backend.cmn.vo.UserVO;

/** 권한 관리 비즈니스 로직. 권한-메뉴 매핑과 사용자 권한 부여를 담당한다. */
@Service("authorityService")
@Transactional(readOnly = true)
public class EgovAuthorityServiceImpl extends EgovAbstractServiceImpl implements EgovAuthorityService {

    private final AuthorityMapper authorityMapper;
    private final MenuMapper menuMapper;
    private final UserMapper userMapper;

    public EgovAuthorityServiceImpl(AuthorityMapper authorityMapper, MenuMapper menuMapper,
            UserMapper userMapper) {
        this.authorityMapper = authorityMapper;
        this.menuMapper = menuMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<AuthorityResponse> selectAuthorityList() {
        return authorityMapper.selectAll().stream().map(AuthorityResponse::from).toList();
    }

    @Override
    public List<Long> selectMenuIds(String authCd) {
        checkAuthorityExists(authCd);
        return authorityMapper.selectMenuIds(authCd);
    }

    @Override
    @Transactional
    public void updateMenuIds(String authCd, List<Long> menuIds) {
        checkAuthorityExists(authCd);
        for (Long menuId : menuIds) {
            menuMapper.selectById(menuId)
                    .orElseThrow(() -> new NotFoundException("메뉴를 찾을 수 없습니다. (menuId=" + menuId + ")"));
        }
        // 지우고 다시 넣는 방식으로 전달받은 목록과 똑같이 맞춘다.
        authorityMapper.deleteMenus(authCd);
        if (!menuIds.isEmpty()) {
            authorityMapper.insertMenus(authCd, menuIds.stream().distinct().toList());
        }
        leaveaTrace("menu authority updated: authCd=" + authCd + ", count=" + menuIds.size());
    }

    @Override
    public List<UserResponse> selectUserList() {
        return userMapper.selectAll().stream().map(UserResponse::from).toList();
    }

    @Override
    @Transactional
    public UserResponse updateUserAuthority(Long userId, String authCd) {
        userMapper.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        checkAuthorityExists(authCd);
        userMapper.updateAuthority(userId, authCd);
        leaveaTrace("user authority granted: userId=" + userId + ", authCd=" + authCd);
        return UserResponse.from(userMapper.selectById(userId).orElseThrow());
    }

    @Override
    public boolean isAdmin(Long userId) {
        return userMapper.selectById(userId)
                .map(UserVO::getAuthCd)
                .filter(ADMIN_AUTH_CD::equals)
                .isPresent();
    }

    private void checkAuthorityExists(String authCd) {
        if (authorityMapper.countByCd(authCd) == 0) {
            throw new NotFoundException("권한을 찾을 수 없습니다. (authCd=" + authCd + ")");
        }
    }
}
