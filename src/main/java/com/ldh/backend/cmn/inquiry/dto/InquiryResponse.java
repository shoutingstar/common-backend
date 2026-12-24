package com.ldh.backend.cmn.inquiry.dto;

import java.time.OffsetDateTime;

import com.ldh.backend.cmn.inquiry.util.InquiryStatus;
import com.ldh.backend.cmn.inquiry.vo.InquiryVO;

/**
 * 문의 한 건. 이미지 파일 경로는 내려보내지 않고 있는지만 알려 준다.
 *
 * @param editable     쓴 사람이 고치거나 지울 수 있는지. 답변이 달리면 못 고친다.
 * @param answerUserNm 답변한 관리자 이름. 관리자에게만 준다.
 */
public record InquiryResponse(
        Long inqryId,
        String inqrySj,
        String inqryCn,
        String loginId,
        String userNm,
        String deptNm,
        boolean hasImage,
        String prcsSttsCd,
        String prcsSttsNm,
        boolean editable,
        String answerCn,
        String answerUserNm,
        OffsetDateTime answerDt,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    /** 문의한 본인에게 줄 응답. */
    public static InquiryResponse forWriter(InquiryVO vo) {
        return of(vo, InquiryStatus.WAITING.equals(vo.getPrcsSttsCd()), null);
    }

    /** 관리자에게 줄 응답. 관리자는 답변만 쓰고 문의는 고치지 않는다. */
    public static InquiryResponse forAdmin(InquiryVO vo) {
        return of(vo, false, vo.getAnswerUserNm());
    }

    private static InquiryResponse of(InquiryVO vo, boolean editable, String answerUserNm) {
        return new InquiryResponse(
                vo.getInqryId(),
                vo.getInqrySj(),
                vo.getInqryCn(),
                vo.getLoginId(),
                vo.getUserNm(),
                vo.getDeptNm(),
                vo.getImgPath() != null,
                vo.getPrcsSttsCd(),
                InquiryStatus.name(vo.getPrcsSttsCd()),
                editable,
                vo.getAnswerCn(),
                answerUserNm,
                vo.getAnswerDt(),
                vo.getRegDt(),
                vo.getUpdDt());
    }
}
