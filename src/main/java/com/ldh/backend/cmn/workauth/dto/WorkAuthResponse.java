package com.ldh.backend.cmn.workauth.dto;

import com.ldh.backend.cmn.workauth.vo.WorkAuthVO;

/** 업무권한 응답. */
public record WorkAuthResponse(
        Long workAuthId,
        String workAuthCd,
        String workAuthNm,
        String workAuthDc,
        int workAuthOrdr,
        String useYn,
        /** 이 업무권한을 쓰는 사용자 수. 0 이 아니면 삭제가 막힌다. */
        int userCnt) {

    public static WorkAuthResponse from(WorkAuthVO workAuth) {
        return new WorkAuthResponse(
                workAuth.getWorkAuthId(),
                workAuth.getWorkAuthCd(),
                workAuth.getWorkAuthNm(),
                workAuth.getWorkAuthDc(),
                workAuth.getWorkAuthOrdr(),
                workAuth.getUseYn(),
                workAuth.getUserCnt());
    }
}
