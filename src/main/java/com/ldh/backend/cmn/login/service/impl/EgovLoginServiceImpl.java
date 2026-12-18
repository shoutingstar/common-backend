package com.ldh.backend.cmn.login.service.impl;

import java.time.OffsetDateTime;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.login.dto.TokenPair;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.exception.UnauthorizedException;
import com.ldh.backend.cmn.login.dao.AuthTokenDAO;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.util.JwtProvider;
import com.ldh.backend.cmn.login.vo.AuthTokenVO;
import com.ldh.backend.cmn.user.vo.UserVO;

import io.jsonwebtoken.Claims;

/**
 * 인증 비즈니스 로직.
 * 전자정부 표준프레임워크의 EgovAbstractServiceImpl 을 상속해 leaveaTrace 로그를 함께 남긴다.
 */
@Service("loginService")
@Transactional(readOnly = true)
public class EgovLoginServiceImpl extends EgovAbstractServiceImpl implements EgovLoginService {

    private final UserDAO userDAO;
    private final AuthTokenDAO authTokenDAO;
    private final JwtProvider jwtProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public EgovLoginServiceImpl(UserDAO userDAO, AuthTokenDAO authTokenDAO, JwtProvider jwtProvider) {
        this.userDAO = userDAO;
        this.authTokenDAO = authTokenDAO;
        this.jwtProvider = jwtProvider;
    }

    @Override
    @Transactional
    public UserResponse insertUser(SignupRequest request) {
        if (userDAO.countByLoginId(request.loginId()) > 0) {
            throw new DuplicateException("이미 사용 중인 로그인 ID 입니다.");
        }
        UserVO user = new UserVO();
        user.setLoginId(request.loginId());
        user.setUserNm(request.userNm());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());
        // 가입 직후에는 일반사용자 권한을 준다. 관리자 권한은 메뉴관리 화면에서 따로 부여한다.
        user.setAuthCd(EgovAuthorityService.DEFAULT_AUTH_CD);
        userDAO.insert(user);
        leaveaTrace("user signed up: loginId=" + request.loginId());
        return UserResponse.from(getUserOrThrow(user.getUserId()));
    }

    @Override
    @Transactional
    public LoginResult login(LoginRequest request) {
        UserVO user = userDAO.selectByLoginId(request.loginId())
                .orElseThrow(() -> new UnauthorizedException("아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            userDAO.updateLoginFail(user.getUserId());
            leaveaTrace("login failed: loginId=" + request.loginId());
            throw new UnauthorizedException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        if (!user.isActive()) {
            throw new UnauthorizedException("사용할 수 없는 계정입니다. 관리자에게 문의하세요.");
        }

        userDAO.updateLoginSuccess(user.getUserId());
        leaveaTrace("login success: loginId=" + request.loginId());

        TokenPair tokens = issueTokens(user);
        return new LoginResult(UserResponse.from(getUserOrThrow(user.getUserId())), tokens);
    }

    @Override
    @Transactional
    public LoginResult refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }
        Claims claims = jwtProvider.parse(refreshToken, "REFRESH");

        AuthTokenVO stored = authTokenDAO.selectActiveByValue(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("만료되었거나 폐기된 토큰입니다."));

        // 토큰 회전: 사용한 Refresh 토큰은 즉시 폐기한다.
        authTokenDAO.revokeByValue(refreshToken);

        UserVO user = getUserOrThrow(jwtProvider.getUserId(claims));
        if (!user.getUserId().equals(stored.getUserId()) || !user.isActive()) {
            throw new UnauthorizedException("사용할 수 없는 계정입니다.");
        }

        TokenPair tokens = issueTokens(user);
        return new LoginResult(UserResponse.from(user), tokens);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        authTokenDAO.revokeByValue(refreshToken);
        leaveaTrace("logout");
    }

    /** Access/Refresh 토큰을 발급하고 Refresh 토큰을 DB 에 저장한다. */
    private TokenPair issueTokens(UserVO user) {
        String accessToken = jwtProvider.createAccessToken(user.getUserId(), user.getLoginId());
        String refreshToken = jwtProvider.createRefreshToken(user.getUserId(), user.getLoginId());

        OffsetDateTime expireDt = OffsetDateTime.now().plus(jwtProvider.getRefreshTokenValidity());
        authTokenDAO.insert(new AuthTokenVO(user.getUserId(), refreshToken, expireDt));

        return new TokenPair(accessToken, refreshToken);
    }

    private UserVO getUserOrThrow(Long userId) {
        return userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userId));
    }
}
