package com.ldh.backend.cmn.ntcn.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.ntcn.vo.NtcnVO;

/**
 * 알림 한 건.
 *
 * @param ntcnCn  덧붙이는 내용. 없으면 null
 * @param linkUrl 누르면 갈 화면 경로
 */
public record NtcnResponse(Long ntcnId, String ntcnSj, String ntcnCn, String linkUrl, boolean read,
        OffsetDateTime regDt) {

    public static NtcnResponse from(NtcnVO vo) {
        return new NtcnResponse(vo.getNtcnId(), vo.getNtcnSj(), vo.getNtcnCn(), vo.getLinkUrl(),
                vo.getReadDt() != null, vo.getRegDt());
    }
}
