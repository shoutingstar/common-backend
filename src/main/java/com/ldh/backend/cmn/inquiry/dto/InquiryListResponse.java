package com.ldh.backend.cmn.inquiry.dto;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.inquiry.util.InquiryStatus;
import com.ldh.backend.cmn.inquiry.vo.InquiryVO;

/** 문의 목록 한 줄. 내용과 답변은 상세에서만 준다. */
public record InquiryListResponse(
        Long inqryId,
        String inqrySj,
        String loginId,
        String userNm,
        String deptNm,
        boolean hasImage,
        String prcsSttsCd,
        String prcsSttsNm,
        OffsetDateTime regDt,
        OffsetDateTime answerDt) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Collections.singletonList(PrvcSubject.label(userNm, loginId));
    }

    public static InquiryListResponse from(InquiryVO vo) {
        return new InquiryListResponse(
                vo.getInqryId(),
                vo.getInqrySj(),
                vo.getLoginId(),
                vo.getUserNm(),
                vo.getDeptNm(),
                vo.getImgPath() != null,
                vo.getPrcsSttsCd(),
                InquiryStatus.name(vo.getPrcsSttsCd()),
                vo.getRegDt(),
                vo.getAnswerDt());
    }
}
