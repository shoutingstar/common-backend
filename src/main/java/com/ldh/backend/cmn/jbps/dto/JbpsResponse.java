package com.ldh.backend.cmn.jbps.dto;

import com.ldh.backend.cmn.jbps.vo.JbpsVO;

/** 직위 응답. */
public record JbpsResponse(
        Long jbpsId,
        String jbpsCd,
        String jbpsNm,
        String jbpsDc,
        int jbpsOrdr,
        String useYn,
        /** 이 직위를 쓰는 사용자 수. 0 이 아니면 삭제가 막힌다. */
        int userCnt) {

    public static JbpsResponse from(JbpsVO jbps) {
        return new JbpsResponse(
                jbps.getJbpsId(),
                jbps.getJbpsCd(),
                jbps.getJbpsNm(),
                jbps.getJbpsDc(),
                jbps.getJbpsOrdr(),
                jbps.getUseYn(),
                jbps.getUserCnt());
    }
}
