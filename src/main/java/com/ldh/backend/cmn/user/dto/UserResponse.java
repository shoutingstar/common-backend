package com.ldh.backend.cmn.user.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.user.vo.UserVO;

/** 사용자 정보 응답. 비밀번호는 절대 담지 않는다. */
public record UserResponse(
        Long userId,
        String loginId,
        String userNm,
        String email,
        String authCd,
        /** 소속 부서 일련번호. 부서를 지정하지 않았으면 null 이다. */
        Long deptId,
        /** 소속 부서명. cmn_dept 를 조인해 읽은 값이다. */
        String deptNm,
        /**
         * 프로필 사진이 있는지. 사진 자체는 GET /api/users/me/profile-image 로 받는다.
         * 저장 경로는 담지 않는다. 서버 폴더 구조가 밖으로 샐 이유가 없다.
         */
        boolean hasProfileImage,
        OffsetDateTime lastLoginDt) {

    public static UserResponse from(UserVO user) {
        return new UserResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getUserNm(),
                user.getEmail(),
                user.getAuthCd(),
                user.getDeptId(),
                user.getDeptNm(),
                user.getProflImgPath() != null && !user.getProflImgPath().isBlank(),
                user.getLastLoginDt());
    }
}
