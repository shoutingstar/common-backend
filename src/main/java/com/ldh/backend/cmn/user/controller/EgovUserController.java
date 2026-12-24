package com.ldh.backend.cmn.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.interceptor.AuthInterceptor;
import com.ldh.backend.cmn.user.dto.MyProfileResponse;
import com.ldh.backend.cmn.user.dto.PasswordChangeRequest;
import com.ldh.backend.cmn.user.dto.ProfileUpdateRequest;
import com.ldh.backend.cmn.user.dto.UserAccountPageResponse;
import com.ldh.backend.cmn.user.dto.UserAccountRequest;
import com.ldh.backend.cmn.user.dto.UserAccountResponse;
import com.ldh.backend.cmn.user.dto.UserAccountSearchRequest;
import com.ldh.backend.cmn.user.dto.UserAuthorityRequest;
import com.ldh.backend.cmn.user.dto.UserDeptRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.user.util.ProfileImageStore.StoredImage;
import com.ldh.backend.cmn.util.ClientIpUtil;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 사용자 API.
 *
 * {@code /api/users/me**} 는 로그인한 본인의 마이페이지라 모든 사용자에게 열려 있고,
 * 나머지는 관리자 전용이다 (WebMvcConfig 의 adminInterceptor 가 가른다).
 * 대상 사용자는 언제나 토큰에서 꺼낸 본인이다. 경로로 받지 않으므로 남의 정보에 닿을 수 없다.
 */
@RestController
@RequestMapping("/api/users")
public class EgovUserController {

    /** 이 API 들을 쓰는 화면 (cmn_program.program_url). 개인정보 접속이력과 업무 이력에 메뉴 이름으로 남는다. */
    private static final String ACCOUNT_PAGE = "/system/user";
    private static final String MENU_PAGE = "/system/menu";
    private static final String MY_PAGE = "/mypage";

    private final EgovUserService userService;

    public EgovUserController(EgovUserService userService) {
        this.userService = userService;
    }

    /** 메뉴관리 > 사용자 권한 탭에 쓰는 전체 목록. */
    @GetMapping
    @PrvcAccess(pageUrl = MENU_PAGE, type = AccessHistCode.PRCS_READ)
    public List<UserResponse> users() {
        List<UserResponse> users = userService.selectUserList();
        PrvcAccessContext.record(users.size(),
                users.stream().map(user -> PrvcSubject.label(user.userNm(), user.loginId())).toList());
        return users;
    }

    /** 사용자 계정 관리: 조건에 맞는 목록 한 쪽. */
    @GetMapping("/accounts")
    @PrvcAccess(pageUrl = ACCOUNT_PAGE, type = AccessHistCode.PRCS_READ)
    public UserAccountPageResponse accounts(
            @RequestParam(required = false) String authCd,
            @RequestParam(required = false) String acntSttsCd,
            @RequestParam(required = false) String loginId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        UserAccountPageResponse response = userService.selectAccountList(
                new UserAccountSearchRequest(authCd, acntSttsCd, loginId, page, size));
        PrvcAccessContext.record(response.content().size(), response.content().stream()
                .map(user -> PrvcSubject.label(user.userNm(), user.loginId())).toList());
        return response;
    }

    /** 사용자 계정 관리: 고를 수 있는 계정상태 (코드 → 한글명). */
    @GetMapping("/accounts/status-codes")
    public Map<String, String> accountStatusCodes() {
        return AccountStatusCode.codes();
    }

    /** 사용자 계정 관리: 권한·직위·부서·계정상태·업무권한·담당 업무 수정. */
    @PutMapping("/{userId}/account")
    @WorkHist(pageUrl = ACCOUNT_PAGE, info = WorkHistCode.INFO_ACCOUNT, type = WorkHistCode.TYPE_UPDATE,
            work = "사용자 계정 수정")
    @PrvcAccess(pageUrl = ACCOUNT_PAGE, type = AccessHistCode.PRCS_UPDATE)
    public UserAccountResponse updateAccount(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long adminUserId,
            @PathVariable Long userId,
            @Valid @RequestBody UserAccountRequest request,
            HttpServletRequest httpRequest) {
        return userService.updateAccount(adminUserId, userId, request, ClientIpUtil.resolve(httpRequest));
    }

    /** 마이페이지: 내 정보 조회. */
    @GetMapping("/me")
    public MyProfileResponse myProfile(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return userService.selectMyProfile(userId);
    }

    /** 마이페이지: 내 정보 수정. */
    @PutMapping("/me")
    @WorkHist(pageUrl = MY_PAGE, info = WorkHistCode.INFO_PROFILE, type = WorkHistCode.TYPE_UPDATE,
            work = "내 정보 수정")
    public MyProfileResponse updateMyProfile(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody ProfileUpdateRequest request) {
        return userService.updateMyProfile(userId, request);
    }

    /** 마이페이지: 비밀번호 변경. 바꾸면 기존 로그인은 모두 끊기므로 다시 로그인해야 한다. */
    @PutMapping("/me/password")
    @WorkHist(pageUrl = MY_PAGE, info = WorkHistCode.INFO_PROFILE, type = WorkHistCode.TYPE_UPDATE,
            work = "비밀번호 변경")
    public ResponseEntity<Void> changePassword(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(userId, request);
        return ResponseEntity.noContent().build();
    }

    /** 마이페이지: 프로필 사진 업로드. */
    @PostMapping("/me/profile-image")
    @WorkHist(pageUrl = MY_PAGE, info = WorkHistCode.INFO_PROFILE, type = WorkHistCode.TYPE_UPDATE,
            work = "프로필 사진 변경")
    public MyProfileResponse uploadProfileImage(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
            @RequestParam("file") MultipartFile file) {
        return userService.updateProfileImage(userId, file);
    }

    /**
     * 마이페이지: 프로필 사진 내려받기.
     *
     * Content-Type 은 파일 내용으로 판정한 값을 직접 단다.
     * nosniff 를 붙여 브라우저가 내용을 보고 HTML 로 해석하지 못하게 막는다.
     */
    @GetMapping("/me/profile-image")
    public ResponseEntity<byte[]> profileImage(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        StoredImage image = userService.selectProfileImage(userId);
        if (image == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Disposition", "inline")
                // 사진을 바꾸면 바로 보여야 하므로 캐시하지 않는다.
                .cacheControl(CacheControl.noStore())
                .body(image.bytes());
    }

    /** 사용자에게 권한을 부여한다. */
    @PutMapping("/{userId}/authority")
    @WorkHist(pageUrl = MENU_PAGE, info = WorkHistCode.INFO_ACCOUNT, type = WorkHistCode.TYPE_UPDATE,
            work = "사용자 권한 변경")
    @PrvcAccess(pageUrl = MENU_PAGE, type = AccessHistCode.PRCS_UPDATE)
    public UserResponse grantAuthority(
            @RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long adminUserId,
            @PathVariable Long userId,
            @Valid @RequestBody UserAuthorityRequest request,
            HttpServletRequest httpRequest) {
        return userService.updateUserAuthority(adminUserId, userId, request, ClientIpUtil.resolve(httpRequest));
    }

    /** 사용자의 소속 부서를 지정한다. deptId 를 비워 보내면 부서 미지정이 된다. */
    @PutMapping("/{userId}/dept")
    @WorkHist(pageUrl = MENU_PAGE, info = WorkHistCode.INFO_ACCOUNT, type = WorkHistCode.TYPE_UPDATE,
            work = "사용자 부서 변경")
    @PrvcAccess(pageUrl = MENU_PAGE, type = AccessHistCode.PRCS_UPDATE)
    public UserResponse setDept(@PathVariable Long userId, @RequestBody UserDeptRequest request) {
        return userService.updateUserDept(userId, request.deptId());
    }
}
