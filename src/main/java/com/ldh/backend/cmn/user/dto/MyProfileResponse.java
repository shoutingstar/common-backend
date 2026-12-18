package com.ldh.backend.cmn.user.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.user.vo.UserVO;

/**
 * 마이페이지에 보여 줄 내 정보.
 *
 * 비밀번호는 담지 않는다.
 * 사진은 저장 경로를 그대로 내보내지 않고 "있는지 여부"만 알려 준다.
 * 서버 폴더 구조가 밖으로 새지 않게 하려는 것이고, 사진 자체는
 * `GET /api/users/me/profile-image` 로 받아 간다.
 */
public record MyProfileResponse(
        Long userId,
        String loginId,
        String userNm,
        String email,
        String authCd,
        String mobileNo,
        String telNo,
        String zipCd,
        String addr,
        String addrDetail,
        boolean hasProfileImage,
        OffsetDateTime regDt,
        OffsetDateTime updDt,
        OffsetDateTime lastLoginDt) {

    public static MyProfileResponse from(UserVO user) {
        return new MyProfileResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getUserNm(),
                user.getEmail(),
                user.getAuthCd(),
                user.getMobileNo(),
                user.getTelNo(),
                user.getZipCd(),
                user.getAddr(),
                user.getAddrDetail(),
                user.getProflImgPath() != null && !user.getProflImgPath().isBlank(),
                user.getRegDt(),
                user.getUpdDt(),
                user.getLastLoginDt());
    }
}
