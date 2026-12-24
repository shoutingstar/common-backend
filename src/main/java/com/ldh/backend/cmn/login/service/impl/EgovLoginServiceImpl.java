package com.ldh.backend.cmn.login.service.impl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.accesshist.service.EgovAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.authhist.service.EgovUseAplyHistService;
import com.ldh.backend.cmn.dept.service.EgovDeptService;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.dto.EmailSendRequest;
import com.ldh.backend.cmn.login.dto.FindIdResponse;
import com.ldh.backend.cmn.login.dto.IdCheckResponse;
import com.ldh.backend.cmn.login.dto.PasswordResetRequest;
import com.ldh.backend.cmn.login.dto.LoginRequest;
import com.ldh.backend.cmn.login.dto.LoginResult;
import com.ldh.backend.cmn.login.dto.SignupOptionsResponse.AuthorityOption;
import com.ldh.backend.cmn.login.dto.SignupOptionsResponse.Option;
import com.ldh.backend.cmn.login.dto.SignupOptionsResponse;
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
import com.ldh.backend.cmn.stplat.service.EgovStplatService;
import com.ldh.backend.cmn.util.JwtProvider;
import com.ldh.backend.cmn.login.service.EmailSender;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.login.util.PasswordPolicy;
import com.ldh.backend.cmn.login.vo.AuthTokenVO;
import com.ldh.backend.cmn.login.vo.EmailAuthVO;
import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.workauth.service.EgovWorkAuthService;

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
    private final EgovAccessHistService accessHistService;
    private final EgovUseAplyHistService useAplyHistService;
    private final EgovAuthorityService authorityService;
    private final EgovDeptService deptService;
    private final EgovWorkAuthService workAuthService;
    private final EgovStplatService stplatService;
    private final SecureRandom random = new SecureRandom();

    public EgovLoginServiceImpl(UserDAO userDAO, AuthTokenDAO authTokenDAO, EmailAuthDAO emailAuthDAO,
            JwtProvider jwtProvider, EmailSender emailSender, PasswordEncoder passwordEncoder,
            EgovAccessHistService accessHistService, EgovUseAplyHistService useAplyHistService,
            EgovAuthorityService authorityService, EgovDeptService deptService,
            EgovWorkAuthService workAuthService,
            EgovStplatService stplatService) {
        this.userDAO = userDAO;
        this.authTokenDAO = authTokenDAO;
        this.emailAuthDAO = emailAuthDAO;
        this.jwtProvider = jwtProvider;
        this.emailSender = emailSender;
        this.passwordEncoder = passwordEncoder;
        this.accessHistService = accessHistService;
        this.useAplyHistService = useAplyHistService;
        this.authorityService = authorityService;
        this.deptService = deptService;
        this.workAuthService = workAuthService;
        this.stplatService = stplatService;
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

    /**
     * 틀리면 예외를 던지지만 그때 올린 시도 횟수는 남아야 한다.
     * 그냥 두면 예외와 함께 되돌아가서 6자리 코드를 끝없이 찍어 볼 수 있다. 그래서 noRollbackFor 를 준다.
     * 이 메서드를 안에서 부르는 findLoginId·resetPassword 에도 같은 설정이 있어야 한다.
     */
    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
    public void verifyEmailCode(String email, String code, String purpose) {
        // 행을 잠그고 읽는다. 그냥 읽으면 동시에 보낸 요청이 모두 "아직 0번" 을 보고 제한을 빠져나간다.
        EmailAuthVO auth = emailAuthDAO.selectLatestByEmailForUpdate(email, purpose)
                .orElseThrow(() -> new BadRequestException("인증코드를 먼저 받으세요."));

        if (auth.isExpired()) {
            throw new BadRequestException("인증코드가 만료되었습니다. 다시 받아 주세요.");
        }
        // 이미 인증을 마친 건도 횟수를 세고 코드를 확인한다.
        // 재설정 API 가 이 메서드로 코드를 다시 확인하므로, 여기서 빼 주면 그쪽으로 찍어 볼 수 있다.
        if (auth.getTryCnt() >= EMAIL_CODE_MAX_TRY) {
            throw new BadRequestException("입력 횟수를 넘었습니다. 인증코드를 다시 받아 주세요.");
        }
        if (!auth.getVrfcCd().equals(code)) {
            emailAuthDAO.updateTryCnt(auth.getEmailAuthId());
            throw new BadRequestException("인증코드가 일치하지 않습니다.");
        }
        if ("Y".equals(auth.getVrfcYn())) {
            return;
        }
        emailAuthDAO.updateVerified(auth.getEmailAuthId());
        leaveaTrace("email verified: " + purpose + " " + email);
    }

    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
    public FindIdResponse findLoginId(String email, String code) {
        verifyEmailCode(email, code, EmailAuthPurpose.FIND_ID);

        UserVO user = userDAO.selectByEmail(email)
                .orElseThrow(() -> new NotFoundException("가입된 계정이 없는 이메일입니다."));

        // 찾기에 쓴 코드는 바로 못 쓰게 만든다.
        emailAuthDAO.expireAllByEmail(email, EmailAuthPurpose.FIND_ID);
        leaveaTrace("login id found: " + email);
        return new FindIdResponse(user.getLoginId(), user.getRegDt());
    }

    /** BadRequestException 에도 커밋된다. 거절하는 검사는 모두 비밀번호를 바꾸기 전에 끝낸다. */
    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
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
    public UserResponse insertUser(SignupRequest request, String accessIp) {
        // 반려된 사람이 같은 이메일로 다시 신청하면 그 계정을 이어 쓴다. 이메일은 아래에서 본인 것인지 확인한다.
        UserVO rejected = userDAO.selectByEmail(request.email())
                .filter(user -> AccountStatusCode.REJECTED.equals(user.getAcntSttsCd()))
                .orElse(null);
        boolean loginIdTaken = userDAO.selectByLoginId(request.loginId())
                .filter(user -> rejected == null || !user.getUserId().equals(rejected.getUserId()))
                .isPresent();
        if (loginIdTaken) {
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
        checkSignupOptions(request);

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
        user.setDeptId(request.deptId());
        user.setChrgWork(request.chrgWork().trim());
        user.setWorkAuthId(request.aplyWorkAuthId());
        // 신청한 계정권한은 승인할 때 붙인다. 그때까지는 일반사용자 권한만 가진 승인대기 계정이다.
        user.setAuthCd(EgovAuthorityService.DEFAULT_AUTH_CD);
        user.setAcntSttsCd(AccountStatusCode.WAITING);
        if (rejected == null) {
            userDAO.insert(user);
        } else {
            user.setUserId(rejected.getUserId());
            if (userDAO.updateReapply(user) == 0) {
                throw new DuplicateException("이미 가입에 사용된 이메일입니다.");
            }
        }
        // 같은 인증으로 두 번 신청하지 못하게 만료시킨다.
        emailAuthDAO.expireAllByEmail(request.email(), EmailAuthPurpose.SIGNUP);
        stplatService.insertSignupAgre(user.getUserId(), request.agreedStplatIds(), accessIp);
        useAplyHistService.insertUseAply(user.getUserId(), request.aplyAuthCd(), accessIp);
        leaveaTrace("user signed up: loginId=" + request.loginId());
        return UserResponse.from(getUserOrThrow(user.getUserId()));
    }

    /**
     * 비밀번호가 틀리면 예외를 던지지만 그때 올린 실패 횟수는 남아야 한다.
     * 그냥 두면 예외와 함께 되돌아가서 몇 번을 틀려도 잠기지 않는다. 그래서 noRollbackFor 를 준다.
     */
    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public LoginResult login(LoginRequest request, String accessIp) {
        // 접속 이력은 성공·실패를 모두 남긴다.
        // 실패 기록은 accessHistService 가 따로 떼어 낸 트랜잭션에 적는다.
        // 아래에서 예외를 던지면 이 트랜잭션은 되돌아가기 때문이다.
        UserVO user = userDAO.selectByLoginId(request.loginId()).orElse(null);
        if (user == null) {
            recordLoginFail(request.loginId(), null, AccessHistCode.FAIL_NO_SUCH_ID, accessIp);
            leaveaTrace("login failed: loginId=" + request.loginId());
            throw new UnauthorizedException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            userDAO.updateLoginFail(user.getUserId(), AccountStatusCode.MAX_LOGIN_FAIL);
            recordLoginFail(request.loginId(), user, AccessHistCode.FAIL_WRONG_PASSWORD, accessIp);
            leaveaTrace("login failed: loginId=" + request.loginId());
            throw new UnauthorizedException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        // 상태는 비밀번호가 맞을 때만 알려 준다. 모르는 사람에게 계정 상태를 흘리지 않기 위해서다.
        if (AccountStatusCode.LOCKED.equals(user.getAcntSttsCd())) {
            recordLoginFail(request.loginId(), user, AccessHistCode.FAIL_LOCKED_USER, accessIp);
            leaveaTrace("login blocked(locked): loginId=" + request.loginId());
            throw new UnauthorizedException("비밀번호를 여러 번 틀려 잠긴 계정입니다. 관리자에게 문의하세요.");
        }
        if (AccountStatusCode.WAITING.equals(user.getAcntSttsCd())) {
            recordLoginFail(request.loginId(), user, AccessHistCode.FAIL_WAITING_USER, accessIp);
            leaveaTrace("login blocked(waiting): loginId=" + request.loginId());
            throw new UnauthorizedException("관리자 승인을 기다리는 계정입니다. 승인되면 로그인할 수 있습니다.");
        }
        if (AccountStatusCode.REJECTED.equals(user.getAcntSttsCd())) {
            recordLoginFail(request.loginId(), user, AccessHistCode.FAIL_REJECTED_USER, accessIp);
            leaveaTrace("login blocked(rejected): loginId=" + request.loginId());
            throw new UnauthorizedException("이용 신청이 반려된 계정입니다. 같은 이메일로 다시 신청할 수 있습니다.");
        }
        if (!user.isActive()) {
            recordLoginFail(request.loginId(), user, AccessHistCode.FAIL_INACTIVE_USER, accessIp);
            leaveaTrace("login blocked: loginId=" + request.loginId());
            throw new UnauthorizedException("사용할 수 없는 계정입니다. 관리자에게 문의하세요.");
        }

        userDAO.updateLoginSuccess(user.getUserId());
        accessHistService.insertLoginSuccess(user, accessIp);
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
        // 누가 나가는지는 토큰을 폐기하기 전에 알아 둬야 한다. 폐기한 뒤에는 찾을 수 없다.
        authTokenDAO.selectActiveByValue(refreshToken)
                .ifPresent(token -> accessHistService.updateLogoutDt(token.getUserId()));

        authTokenDAO.revokeByValue(refreshToken);
        leaveaTrace("logout");
    }

    @Override
    public SignupOptionsResponse selectSignupOptions() {
        return new SignupOptionsResponse(
                authorityService.selectAuthorityList().stream()
                        .filter(authority -> "Y".equals(authority.useYn()))
                        .map(authority -> new AuthorityOption(authority.authCd(), authority.authNm()))
                        .toList(),
                deptService.selectDeptList().stream()
                        .filter(dept -> "Y".equals(dept.useYn()))
                        .map(dept -> new Option(dept.deptId(), dept.deptNm()))
                        .toList(),
                workAuthService.selectWorkAuthList().stream()
                        .filter(workAuth -> "Y".equals(workAuth.useYn()))
                        .map(workAuth -> new Option(workAuth.workAuthId(), workAuth.workAuthNm()))
                        .toList());
    }

    /** 고를 수 있는 값만 받는다. 화면을 거치지 않고 부르면 미사용 부서나 없는 권한이 올 수 있다. */
    private void checkSignupOptions(SignupRequest request) {
        SignupOptionsResponse options = selectSignupOptions();
        if (options.authorities().stream().noneMatch(a -> a.authCd().equals(request.aplyAuthCd()))) {
            throw new BadRequestException("신청할 수 없는 계정권한입니다.");
        }
        if (request.deptId() != null
                && options.depts().stream().noneMatch(dept -> dept.id().equals(request.deptId()))) {
            throw new BadRequestException("선택할 수 없는 부서입니다.");
        }
        if (request.aplyWorkAuthId() != null
                && options.workAuths().stream().noneMatch(w -> w.id().equals(request.aplyWorkAuthId()))) {
            throw new BadRequestException("신청할 수 없는 업무권한입니다.");
        }
    }

    /** 빈 문자열은 DB 에 NULL 로 넣는다. 선택 입력 칸을 비워서 보낼 때를 위한 것이다. */
    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    /** Access/Refresh 토큰을 발급하고 Refresh 토큰을 DB 에 저장한다. */
    /**
     * 실패 이력을 남긴다. 기록하다 터져도 로그인 처리는 그대로 간다.
     * 비밀번호가 틀린 사람에게 401 대신 500 을 돌려주면 안 된다.
     * 대신 조용히 넘기지 않고 흔적을 남긴다.
     */
    private void recordLoginFail(String loginId, UserVO user, String failRsn, String accessIp) {
        try {
            accessHistService.insertLoginFail(loginId, user, failRsn, accessIp);
        } catch (RuntimeException e) {
            leaveaTrace("access hist insert failed: loginId=" + loginId + ", " + e.getMessage());
        }
    }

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
