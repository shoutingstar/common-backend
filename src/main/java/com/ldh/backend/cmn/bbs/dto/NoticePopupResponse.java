package com.ldh.backend.cmn.bbs.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.bbs.vo.BbsVO;

/** 메인화면에 팝업으로 띄울 공지 하나. */
public record NoticePopupResponse(
        Long bbsId,
        String bbsSj,
        String bbsCn,
        String ntcTyCd,
        String ntcTyNm,
        Integer fileCnt,
        OffsetDateTime regDt) {

    public static NoticePopupResponse from(BbsVO vo) {
        return new NoticePopupResponse(vo.getBbsId(), vo.getBbsSj(), vo.getBbsCn(),
                vo.getNtcTyCd(), vo.getNtcTyNm(), vo.getFileCnt(), vo.getRegDt());
    }
}
