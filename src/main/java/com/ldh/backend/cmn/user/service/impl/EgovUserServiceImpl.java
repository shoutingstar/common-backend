package com.ldh.backend.cmn.user.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.authority.dao.AuthorityDAO;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 사용자 관리 비즈니스 로직. */
@Service("userService")
@Transactional(readOnly = true)
public class EgovUserServiceImpl extends EgovAbstractServiceImpl implements EgovUserService {

    private final UserDAO userDAO;
    private final AuthorityDAO authorityDAO;

    public EgovUserServiceImpl(UserDAO userDAO, AuthorityDAO authorityDAO) {
        this.userDAO = userDAO;
        this.authorityDAO = authorityDAO;
    }

    @Override
    public List<UserResponse> selectUserList() {
        return userDAO.selectAll().stream().map(UserResponse::from).toList();
    }

    @Override
    public UserResponse selectUser(Long userId) {
        return UserResponse.from(getUserOrThrow(userId));
    }

    @Override
    @Transactional
    public UserResponse updateUserAuthority(Long userId, String authCd) {
        getUserOrThrow(userId);
        if (authorityDAO.countByCd(authCd) == 0) {
            throw new NotFoundException("권한을 찾을 수 없습니다. (authCd=" + authCd + ")");
        }
        userDAO.updateAuthority(userId, authCd);
        leaveaTrace("user authority granted: userId=" + userId + ", authCd=" + authCd);
        return UserResponse.from(getUserOrThrow(userId));
    }

    @Override
    public boolean isAdmin(Long userId) {
        return userDAO.selectById(userId)
                .map(UserVO::getAuthCd)
                .filter(EgovAuthorityService.ADMIN_AUTH_CD::equals)
                .isPresent();
    }

    private UserVO getUserOrThrow(Long userId) {
        return userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
    }
}
