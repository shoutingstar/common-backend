package com.ldh.backend.cmn.user.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.user.util.AccountStatusCode;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 사용자 계정 관리 화면의 한 줄. 비밀번호·연락처·주소는 담지 않는다. */
public record UserAccountResponse(
        Long userId,
        String authCd,
        String authNm,
        String loginId,
        String userNm,
        Long jbpsId,
        String jbpsNm,
        Long deptId,
        String deptNm,
        Long workAuthId,
        String workAuthNm,
        String chrgWork,
        String acntSttsCd,
        String acntSttsNm,
        /** 계정상태가 마지막으로 바뀐 일시. 바뀐 적이 없으면 null 이다. */
        OffsetDateTime sttsChgDt) {

    public static UserAccountResponse from(UserVO user) {
        return new UserAccountResponse(
                user.getUserId(),
                user.getAuthCd(),
                user.getAuthNm(),
                user.getLoginId(),
                user.getUserNm(),
                user.getJbpsId(),
                user.getJbpsNm(),
                user.getDeptId(),
                user.getDeptNm(),
                user.getWorkAuthId(),
                user.getWorkAuthNm(),
                user.getChrgWork(),
                user.getAcntSttsCd(),
                AccountStatusCode.name(user.getAcntSttsCd()),
                user.getSttsChgDt());
    }
}
