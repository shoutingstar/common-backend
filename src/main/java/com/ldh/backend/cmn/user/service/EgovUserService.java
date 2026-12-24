package com.ldh.backend.cmn.user.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ldh.backend.cmn.user.dto.MyProfileResponse;
import com.ldh.backend.cmn.user.dto.PasswordChangeRequest;
import com.ldh.backend.cmn.user.dto.ProfileUpdateRequest;
import com.ldh.backend.cmn.user.dto.UserAccountPageResponse;
import com.ldh.backend.cmn.user.dto.UserAccountRequest;
import com.ldh.backend.cmn.user.dto.UserAccountResponse;
import com.ldh.backend.cmn.user.dto.UserAccountSearchRequest;
import com.ldh.backend.cmn.user.dto.UserAuthorityRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.util.ProfileImageStore.StoredImage;

/** 사용자 관리 서비스 인터페이스. 사용자 조회·권한 부여와 마이페이지를 담당한다. */
public interface EgovUserService {

    /** 사용자 목록 (권한 부여 화면용). */
    List<UserResponse> selectUserList();

    /** 사용자 일련번호로 사용자 정보를 조회한다. */
    UserResponse selectUser(Long userId);

    /** 사용자에게 권한을 부여한다. 권한이 바뀌면 처리 사유가 있어야 하고 권한변경이력에 남는다. */
    UserResponse updateUserAuthority(Long adminUserId, Long userId, UserAuthorityRequest request, String accessIp);

    /** 관리자가 사용자의 소속 부서를 지정한다. deptId 가 null 이면 부서 미지정으로 되돌린다. */
    UserResponse updateUserDept(Long userId, Long deptId);

    /** 계정 관리 화면 목록 한 쪽. */
    UserAccountPageResponse selectAccountList(UserAccountSearchRequest search);

    /**
     * 관리자가 권한·직위·부서·계정상태·업무권한·담당 업무를 바꾼다.
     * 계정권한이나 업무권한이 바뀌면 처리 사유가 있어야 하고 권한변경이력에 남는다.
     * 본인의 권한과 계정상태는 바꿀 수 없다. 정상이 아닌 상태로 바꾸면 그 사용자의 로그인을 끊는다.
     */
    UserAccountResponse updateAccount(Long adminUserId, Long userId, UserAccountRequest request, String accessIp);

    /** 마이페이지에 보여 줄 내 정보. */
    MyProfileResponse selectMyProfile(Long userId);

    /** 마이페이지에서 고친 내 정보를 저장한다. */
    MyProfileResponse updateMyProfile(Long userId, ProfileUpdateRequest request);

    /** 기존 비밀번호를 확인하고 새 비밀번호로 바꾼다. 바꾸면 기존 로그인 세션은 모두 끊긴다. */
    void changePassword(Long userId, PasswordChangeRequest request);

    /** 프로필 사진을 올린다. 쓰던 사진이 있으면 지운다. */
    MyProfileResponse updateProfileImage(Long userId, MultipartFile file);

    /** 프로필 사진을 읽는다. 없으면 null. */
    StoredImage selectProfileImage(Long userId);

    /** 해당 사용자가 관리자 권한인지. 잠기거나 정지된 계정이면 관리자로 보지 않는다. */
    boolean isAdmin(Long userId);
}
