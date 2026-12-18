package com.ldh.backend.cmn.login.service.impl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.EmailSendRequest;
import com.ldh.backend.cmn.login.dto.FindIdResponse;
import com.ldh.backend.cmn.login.dto.IdCheckResponse;
import com.ldh.backend.cmn.login.dto.PasswordResetRequest;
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
import com.ldh.backend.cmn.login.service.EmailSender;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.login.util.PasswordPolicy;
import com.ldh.backend.cmn.login.vo.AuthTokenVO;
import com.ldh.backend.cmn.login.vo.EmailAuthVO;
import com.ldh.backend.cmn.user.vo.UserVO;

import io.jsonwebtoken.Claims;

/**
 * 인증 비즈니스 로직.
 * 전자정부 표준프레임워크의 EgovAbstractServiceImpl 을 상속해 leaveaTrace 로그를 함께 남긴다.
 */
@Service("loginService")
@Transactional(readOnly = true)
public class EgovLoginServiceImpl extends EgovAbstractServiceImpl implements EgovLoginService {

    /** 인증코드 유효 시간. */
    private static final Duration EMAIL_CODE_VALIDITY = Duration.ofMinutes(10);
    /** 인증코드 입력 허용 횟수. 넘으면 다시 받아야 한다. */
    private static final int EMAIL_CODE_MAX_TRY = 5;

    private final UserDAO userDAO;
    private final AuthTokenDAO authTokenDAO;
    private final EmailAuthDAO emailAuthDAO;
    private final JwtProvider jwtProvider;
    private final EmailSender emailSender;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public EgovLoginServiceImpl(UserDAO userDAO, AuthTokenDAO authTokenDAO, EmailAuthDAO emailAuthDAO,
            JwtProvider jwtProvider, EmailSender emailSender, PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.authTokenDAO = authTokenDAO;
        this.emailAuthDAO = emailAuthDAO;
        this.jwtProvider = jwtProvider;
        this.emailSender = emailSender;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public IdCheckResponse checkLoginId(String loginId) {
        if (loginId == null || loginId.isBlank()) {
            throw new BadRequestException("아이디를 입력하세요.");
        }
        return new IdCheckResponse(loginId, userDAO.countByLoginId(loginId) == 0);
    }

    @Override
    @Transactional
    public void sendEmailCode(String email, String purpose) {
        boolean registered = userDAO.countByEmail(email) > 0;

        if (EmailAuthPurpose.requiresExistingUser(purpose)) {
            // 아이디 찾기·비밀번호 재설정은 가입한 이메일이어야 한다.
            if (!registered) {
                throw new NotFoundException("가입된 계정이 없는 이메일입니다.");
            }
        } else if (registered) {
            // 가입은 반대로, 이미 쓰인 이메일이면 코드를 보내지 않는다.
            throw new DuplicateException("이미 가입에 사용된 이메일입니다.");
        }

        // 같은 목적으로 이전에 보낸 코드는 못 쓰게 만료시킨다.
        emailAuthDAO.expireByEmail(email, purpose);

        String code = String.format("%06d", random.nextInt(1_000_000));
        emailAuthDAO.insert(
                new EmailAuthVO(email, purpose, code, OffsetDateTime.now().plus(EMAIL_CODE_VALIDITY)));
        emailSender.sendVerificationCode(email, code);
        leaveaTrace("email code sent: " + purpose + " " + email);
    }

    @Override
    @Transactional
    public void verifyEmailCode(String email, String code, String purpose) {
        EmailAuthVO auth = emailAuthDAO.selectLatestByEmail(email, purpose)
                .orElseThrow(() -> new BadRequestException("인증코드를 먼저 받으세요."));

        if (auth.isExpired()) {
            throw new BadRequestException("인증코드가 만료되었습니다. 다시 받아 주세요.");
        }
        if ("Y".equals(auth.getVrfcYn())) {
            // 이미 인증을 마친 건이라도 코드가 맞아야 통과시킨다.
            // 재설정 API 가 이 메서드로 코드를 다시 확인하기 때문이다.
            if (!auth.getVrfcCd().equals(code)) {
                throw new BadRequestException("인증코드가 일치하지 않습니다.");
            }
            return;
        }
        if (auth.getTryCnt() >= EMAIL_CODE_MAX_TRY) {
            throw new BadRequestException("입력 횟수를 넘었습니다. 인증코드를 다시 받아 주세요.");
        }
        if (!auth.getVrfcCd().equals(code)) {
            emailAuthDAO.updateTryCnt(auth.getEmailAuthId());
            throw new BadRequestException("인증코드가 일치하지 않습니다.");
        }
        emailAuthDAO.updateVerified(auth.getEmailAuthId());
        leaveaTrace("email verified: " + purpose + " " + email);
    }

    @Override
    @Transactional
    public FindIdResponse findLoginId(String email, String code) {
        verifyEmailCode(email, code, EmailAuthPurpose.FIND_ID);

        UserVO user = userDAO.selectByEmail(email)
                .orElseThrow(() -> new NotFoundException("가입된 계정이 없는 이메일입니다."));

        // 찾기에 쓴 코드는 바로 못 쓰게 만든다.
        emailAuthDAO.expireAllByEmail(email, EmailAuthPurpose.FIND_ID);
        leaveaTrace("login id found: " + email);
        return new FindIdResponse(user.getLoginId(), user.getRegDt());
    }

    @Override
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        // 화면이 "인증했다"고 말하는 것을 믿지 않고 서버에서 코드를 다시 확인한다.
        verifyEmailCode(request.email(), request.code(), EmailAuthPurpose.RESET_PW);

        UserVO user = userDAO.selectByEmail(request.email())
                .orElseThrow(() -> new NotFoundException("가입된 계정이 없는 이메일입니다."));

        if (!request.password().equals(request.passwordConfirm())) {
            throw new BadRequestException("비밀번호와 비밀번호 확인이 다릅니다.");
        }
        PasswordPolicy.validate(request.password());
        if (request.password().toLowerCase().contains(user.getLoginId().toLowerCase())) {
            throw new BadRequestException("비밀번호에 아이디를 넣을 수 없습니다.");
        }
        if (passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadRequestException("지금 쓰고 있는 비밀번호와 다른 비밀번호를 입력하세요.");
        }

        userDAO.updatePassword(user.getUserId(), passwordEncoder.encode(request.password()));

        // 비밀번호가 바뀌었으니 기존 로그인 세션은 전부 끊는다.
        authTokenDAO.revokeAllByUserId(user.getUserId());
        // 같은 코드로 두 번 재설정하지 못하게 만료시킨다.
        emailAuthDAO.expireAllByEmail(request.email(), EmailAuthPurpose.RESET_PW);
        leaveaTrace("password reset: " + user.getLoginId());
    }

    @Override
    @Transactional
    public UserResponse insertUser(SignupRequest request) {
        if (userDAO.countByLoginId(request.loginId()) > 0) {
            throw new DuplicateException("이미 사용 중인 로그인 ID 입니다.");
        }
        if (!request.password().equals(request.passwordConfirm())) {
            throw new BadRequestException("비밀번호와 비밀번호 확인이 다릅니다.");
        }
        PasswordPolicy.validate(request.password());
        if (request.password().contains(request.loginId())) {
            throw new BadRequestException("비밀번호에 아이디를 넣을 수 없습니다.");
        }
        if (userDAO.countByEmail(request.email()) > 0) {
            throw new DuplicateException("이미 가입에 사용된 이메일입니다.");
        }
        // 이메일 소유 확인을 마치지 않으면 가입시키지 않는다.
        if (emailAuthDAO.countVerified(request.email(), EmailAuthPurpose.SIGNUP) == 0) {
            throw new BadRequestException("이메일 인증을 먼저 끝내 주세요.");
        }

        UserVO user = new UserVO();
        user.setLoginId(request.loginId());
        user.setUserNm(request.userNm());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());
        user.setMobileNo(request.mobileNo());
        user.setTelNo(blankToNull(request.telNo()));
        user.setZipCd(request.zipCd());
        user.setAddr(request.addr());
        user.setAddrDetail(request.addrDetail());
        user.setEmailVrfcYn("Y");
        user.setAgreeDt(OffsetDateTime.now());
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

    /** 빈 문자열은 DB 에 NULL 로 넣는다. 선택 입력 칸을 비워서 보낼 때를 위한 것이다. */
    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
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
