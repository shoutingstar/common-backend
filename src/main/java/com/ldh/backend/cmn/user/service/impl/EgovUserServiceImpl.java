package com.ldh.backend.cmn.user.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.authhist.service.EgovAuthChgHistService;
import com.ldh.backend.cmn.authority.dao.AuthorityDAO;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.dept.dao.DeptDAO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.jbps.dao.JbpsDAO;
import com.ldh.backend.cmn.login.dao.AuthTokenDAO;
import com.ldh.backend.cmn.login.util.PasswordPolicy;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.MyProfileResponse;
import com.ldh.backend.cmn.user.dto.PasswordChangeRequest;
import com.ldh.backend.cmn.user.dto.ProfileUpdateRequest;
import com.ldh.backend.cmn.user.dto.UserAccountPageResponse;
import com.ldh.backend.cmn.user.dto.UserAccountRequest;
import com.ldh.backend.cmn.user.dto.UserAccountResponse;
import com.ldh.backend.cmn.user.dto.UserAccountSearchRequest;
import com.ldh.backend.cmn.user.dto.UserAuthorityRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.util.ImageStore;
import com.ldh.backend.cmn.util.ImageStore.StoredImage;
import com.ldh.backend.cmn.user.vo.UserVO;
import com.ldh.backend.cmn.workauth.dao.WorkAuthDAO;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 사용자 관리 비즈니스 로직. */
@Service("userService")
@Transactional(readOnly = true)
public class EgovUserServiceImpl extends EgovAbstractServiceImpl implements EgovUserService {

    /** 프로필 사진을 둘 하위 폴더. */
    private static final String PROFILE_DIR = "profile";

    private final UserDAO userDAO;
    private final AuthorityDAO authorityDAO;
    private final DeptDAO deptDAO;
    private final JbpsDAO jbpsDAO;
    private final WorkAuthDAO workAuthDAO;
    // 비밀번호를 바꾸면 기존 토큰을 끊어야 해서 로그인 기능의 DAO 를 함께 쓴다.
    private final AuthTokenDAO authTokenDAO;
    private final PasswordEncoder passwordEncoder;
    private final ImageStore imageStore;
    private final EgovAuthChgHistService authChgHistService;

    public EgovUserServiceImpl(UserDAO userDAO, AuthorityDAO authorityDAO, DeptDAO deptDAO,
            JbpsDAO jbpsDAO, WorkAuthDAO workAuthDAO, AuthTokenDAO authTokenDAO,
            PasswordEncoder passwordEncoder, ImageStore imageStore,
            EgovAuthChgHistService authChgHistService) {
        this.userDAO = userDAO;
        this.authorityDAO = authorityDAO;
        this.deptDAO = deptDAO;
        this.jbpsDAO = jbpsDAO;
        this.workAuthDAO = workAuthDAO;
        this.authTokenDAO = authTokenDAO;
        this.passwordEncoder = passwordEncoder;
        this.imageStore = imageStore;
        this.authChgHistService = authChgHistService;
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
    public UserResponse updateUserAuthority(Long adminUserId, Long userId, UserAuthorityRequest request,
            String accessIp) {
        String authCd = request.authCd();
        UserVO stored = getUserOrThrow(userId);
        recordTarget(stored);
        checkApproved(stored);
        if (authorityDAO.countByCd(authCd) == 0) {
            throw new NotFoundException("권한을 찾을 수 없습니다. (authCd=" + authCd + ")");
        }
        boolean authChanged = !authCd.equals(stored.getAuthCd());
        if (authChanged && userId.equals(adminUserId)) {
            throw new BadRequestException("본인의 권한과 계정상태는 바꿀 수 없습니다.");
        }
        String prcsRsn = checkedReason(authChanged, request.prcsRsn());

        userDAO.updateAuthority(userId, authCd);
        leaveaTrace("user authority granted: userId=" + userId + ", authCd=" + authCd);
        UserVO updated = getUserOrThrow(userId);
        if (authChanged) {
            authChgHistService.insertAuthChg(adminUserId, stored, updated, prcsRsn, accessIp);
        }
        recordAccountChanges(stored, updated);
        return UserResponse.from(updated);
    }

    @Override
    public MyProfileResponse selectMyProfile(Long userId) {
        return MyProfileResponse.from(getUserOrThrow(userId));
    }

    @Override
    @Transactional
    public MyProfileResponse updateMyProfile(Long userId, ProfileUpdateRequest request) {
        UserVO user = getUserOrThrow(userId);
        WorkHistContext.detail(changedProfileItems(user, request));

        user.setUserNm(request.userNm().trim());
        user.setMobileNo(request.mobileNo().trim());
        // 집전화는 선택 입력이라 비우면 NULL 로 돌려놓는다.
        user.setTelNo(blankToNull(request.telNo()));
        user.setZipCd(request.zipCd().trim());
        user.setAddr(request.addr().trim());
        user.setAddrDetail(request.addrDetail().trim());

        userDAO.updateProfile(user);
        leaveaTrace("profile updated: userId=" + userId);
        return MyProfileResponse.from(getUserOrThrow(userId));
    }

    @Override
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        UserVO user = getUserOrThrow(userId);

        // 본인 확인. 이메일 인증 대신 기존 비밀번호를 쓴다.
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BadRequestException("기존 비밀번호가 올바르지 않습니다.");
        }
        if (!request.newPassword().equals(request.newPasswordConfirm())) {
            throw new BadRequestException("새 비밀번호와 새 비밀번호 확인이 다릅니다.");
        }
        // 규칙은 가입·재설정과 같은 PasswordPolicy 한 곳에서 본다.
        PasswordPolicy.validate(request.newPassword());
        if (request.newPassword().toLowerCase().contains(user.getLoginId().toLowerCase())) {
            throw new BadRequestException("비밀번호에 아이디를 넣을 수 없습니다.");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new BadRequestException("지금 쓰고 있는 비밀번호와 다른 비밀번호를 입력하세요.");
        }

        userDAO.updatePassword(userId, passwordEncoder.encode(request.newPassword()));
        // 비밀번호가 바뀌었으니 다른 기기에 남은 로그인까지 전부 끊는다. 쓰던 기기도 다시 로그인해야 한다.
        authTokenDAO.revokeAllByUserId(userId);
        leaveaTrace("password changed: userId=" + userId);
    }

    @Override
    @Transactional
    public MyProfileResponse updateProfileImage(Long userId, MultipartFile file) {
        UserVO user = getUserOrThrow(userId);
        String oldPath = user.getProflImgPath();

        String newPath = imageStore.save(PROFILE_DIR, String.valueOf(userId), file);
        userDAO.updateProfileImage(userId, newPath);
        // 저장에 성공한 뒤에 옛 파일을 지운다. 순서를 바꾸면 실패했을 때 사진이 사라진다.
        imageStore.deleteQuietly(oldPath);

        leaveaTrace("profile image updated: userId=" + userId);
        return MyProfileResponse.from(getUserOrThrow(userId));
    }

    @Override
    public StoredImage selectProfileImage(Long userId) {
        return imageStore.read(getUserOrThrow(userId).getProflImgPath());
    }

    @Override
    public boolean isAdmin(Long userId) {
        // 정지된 관리자가 남은 Access 토큰으로 관리 API 를 계속 쓰지 못하게 상태도 함께 본다.
        return userDAO.selectById(userId)
                .filter(UserVO::isActive)
                .map(UserVO::getAuthCd)
                .filter(EgovAuthorityService.ADMIN_AUTH_CD::equals)
                .isPresent();
    }

    /** 빈 문자열은 NULL 로 바꾼다. 선택 입력 칸을 비웠을 때 빈 문자열이 남지 않게 하려는 것이다. */
    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public UserAccountPageResponse selectAccountList(UserAccountSearchRequest search) {
        int page = search.pageOrFirst();
        int size = search.sizeOrDefault();
        long totalCount = userDAO.countAccountList(
                search.authCdOrNull(), search.acntSttsCdOrNull(), search.loginIdPatternOrNull());
        List<UserAccountResponse> content = userDAO.selectAccountList(
                search.authCdOrNull(), search.acntSttsCdOrNull(), search.loginIdPatternOrNull(),
                Math.multiplyExact(page - 1, size), size)
                .stream().map(UserAccountResponse::from).toList();
        return UserAccountPageResponse.of(content, page, size, totalCount);
    }

    @Override
    @Transactional
    public UserAccountResponse updateAccount(Long adminUserId, Long userId, UserAccountRequest request,
            String accessIp) {
        UserVO user = getUserOrThrow(userId);
        recordTarget(user);
        checkApproved(user);

        if (!AccountStatusCode.isAssignable(request.acntSttsCd())) {
            throw new BadRequestException("계정상태가 올바르지 않습니다.");
        }
        // 스스로 권한을 내리거나 계정을 막으면 되돌려 줄 관리자가 없을 수 있다.
        if (userId.equals(adminUserId)
                && (!request.authCd().equals(user.getAuthCd())
                        || !Objects.equals(request.workAuthId(), user.getWorkAuthId())
                        || !request.acntSttsCd().equals(user.getAcntSttsCd()))) {
            throw new BadRequestException("본인의 권한과 계정상태는 바꿀 수 없습니다.");
        }
        if (authorityDAO.countByCd(request.authCd()) == 0) {
            throw new NotFoundException("권한을 찾을 수 없습니다. (authCd=" + request.authCd() + ")");
        }
        if (request.jbpsId() != null && jbpsDAO.selectById(request.jbpsId()).isEmpty()) {
            throw new NotFoundException("직위를 찾을 수 없습니다. (jbpsId=" + request.jbpsId() + ")");
        }
        if (request.deptId() != null && deptDAO.selectById(request.deptId()).isEmpty()) {
            throw new NotFoundException("부서를 찾을 수 없습니다. (deptId=" + request.deptId() + ")");
        }

        if (request.workAuthId() != null && workAuthDAO.selectById(request.workAuthId()).isEmpty()) {
            throw new NotFoundException("업무권한을 찾을 수 없습니다. (workAuthId=" + request.workAuthId() + ")");
        }
        boolean authChanged = !request.authCd().equals(user.getAuthCd())
                || !Objects.equals(request.workAuthId(), user.getWorkAuthId());
        String prcsRsn = checkedReason(authChanged, request.prcsRsn());
        String chrgWork = request.chrgWork() == null ? null : blankToNull(request.chrgWork().trim());

        userDAO.updateAccount(userId, request.authCd(), request.jbpsId(), request.deptId(),
                request.acntSttsCd(), request.workAuthId(), chrgWork);
        if (!AccountStatusCode.NORMAL.equals(request.acntSttsCd())) {
            // 막은 계정이 남은 Refresh 토큰으로 계속 들어오지 못하게 한다.
            authTokenDAO.revokeAllByUserId(userId);
        }
        leaveaTrace("user account updated: userId=" + userId + ", authCd=" + request.authCd()
                + ", acntSttsCd=" + request.acntSttsCd() + ", by=" + adminUserId);
        UserVO updated = getUserOrThrow(userId);
        if (authChanged) {
            authChgHistService.insertAuthChg(adminUserId, user, updated, prcsRsn, accessIp);
        }
        recordAccountChanges(user, updated);
        return UserAccountResponse.from(updated);
    }

    @Override
    @Transactional
    public UserResponse updateUserDept(Long userId, Long deptId) {
        UserVO stored = getUserOrThrow(userId);
        recordTarget(stored);
        checkApproved(stored);
        // 부서를 비우는 것(미지정)은 허용한다. 값을 줬다면 있는 부서여야 한다.
        if (deptId != null && deptDAO.selectById(deptId).isEmpty()) {
            throw new NotFoundException("부서를 찾을 수 없습니다. (deptId=" + deptId + ")");
        }
        userDAO.updateDept(userId, deptId);
        leaveaTrace("user dept set: userId=" + userId + ", deptId=" + deptId);
        UserVO updated = getUserOrThrow(userId);
        recordAccountChanges(stored, updated);
        return UserResponse.from(updated);
    }

    /** 승인 전 계정은 이용 신청 처리로만 바꾼다. 여기서 정상으로 돌리면 승인 기록 없이 들어오게 된다. */
    private void checkApproved(UserVO user) {
        if (!AccountStatusCode.isApproved(user.getAcntSttsCd())) {
            throw new BadRequestException("승인되지 않은 계정입니다. 접근권한이력조회에서 이용 신청을 먼저 처리하세요.");
        }
    }

    /** 권한이 바뀌면 처리 사유가 있어야 한다. 앞뒤 공백을 뺀 사유를 돌려준다. */
    private static String checkedReason(boolean authChanged, String prcsRsn) {
        if (authChanged && (prcsRsn == null || prcsRsn.isBlank())) {
            throw new BadRequestException("권한을 바꾸려면 처리 사유를 입력하세요.");
        }
        return prcsRsn == null ? null : prcsRsn.trim();
    }

    /** 누구를 다루는지 업무 이력에 알려 둔다. 뒤에서 거절되어도 대상은 남는다. */
    private void recordTarget(UserVO user) {
        String label = PrvcSubject.label(user.getUserNm(), user.getLoginId());
        WorkHistContext.target(label);
        WorkHistContext.detail(label);
    }

    /** '홍길동(hong) - 계정권한: 일반사용자 → 관리자'. 바뀐 것만 업무 이력에 적는다. */
    private void recordAccountChanges(UserVO before, UserVO after) {
        List<String> changes = new ArrayList<>();
        addChange(changes, "계정권한", before.getAuthNm(), after.getAuthNm());
        addChange(changes, "업무권한", before.getWorkAuthNm(), after.getWorkAuthNm());
        addChange(changes, "직위", before.getJbpsNm(), after.getJbpsNm());
        addChange(changes, "부서", before.getDeptNm(), after.getDeptNm());
        addChange(changes, "담당 업무", before.getChrgWork(), after.getChrgWork());
        addChange(changes, "계정상태", AccountStatusCode.name(before.getAcntSttsCd()),
                AccountStatusCode.name(after.getAcntSttsCd()));
        WorkHistContext.detail(PrvcSubject.label(before.getUserNm(), before.getLoginId()) + " - "
                + (changes.isEmpty() ? "바뀐 내용 없음" : String.join(", ", changes)));
    }

    private static void addChange(List<String> changes, String item, String before, String after) {
        if (!Objects.equals(before, after)) {
            changes.add(item + ": " + WorkHistContext.change(before, after));
        }
    }

    /** 바뀐 항목의 이름만 준다. 연락처와 주소의 값은 업무 이력에 적지 않는다. */
    private String changedProfileItems(UserVO before, ProfileUpdateRequest request) {
        List<String> items = new ArrayList<>();
        if (!request.userNm().trim().equals(before.getUserNm())) {
            items.add("이름");
        }
        if (!request.mobileNo().trim().equals(before.getMobileNo())) {
            items.add("휴대전화번호");
        }
        if (!Objects.equals(blankToNull(request.telNo()), before.getTelNo())) {
            items.add("집전화번호");
        }
        if (!request.zipCd().trim().equals(before.getZipCd())
                || !request.addr().trim().equals(before.getAddr())
                || !request.addrDetail().trim().equals(before.getAddrDetail())) {
            items.add("주소");
        }
        return items.isEmpty() ? "바뀐 내용 없음" : String.join(", ", items);
    }

    private UserVO getUserOrThrow(Long userId) {
        return userDAO.selectById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
    }
}
