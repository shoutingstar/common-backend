package com.ldh.backend.cmn.bbs.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.bbs.vo.BbsVO;

/**
 * 목록의 한 줄. 모두가 보는 글이라 작성자는 이름만 주고 아이디는 주지 않는다.
 *
 * @param ntcTyCd 공지유형. 자유게시판에서는 뜻이 없다.
 */
public record BbsListResponse(
        Long bbsId,
        String bbsSj,
        boolean topFix,
        String ntcTyCd,
        String ntcTyNm,
        String userNm,
        Integer inqireCo,
        Integer fileCnt,
        OffsetDateTime regDt) {

    public static BbsListResponse from(BbsVO vo) {
        return new BbsListResponse(vo.getBbsId(), vo.getBbsSj(), "Y".equals(vo.getTopFixYn()),
                vo.getNtcTyCd(), vo.getNtcTyNm(),
                vo.getUserNm(), vo.getInqireCo(), vo.getFileCnt(), vo.getRegDt());
    }
}
