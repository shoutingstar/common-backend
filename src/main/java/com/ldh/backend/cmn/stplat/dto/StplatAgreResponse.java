package com.ldh.backend.cmn.stplat.dto;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.stplat.vo.StplatAgreVO;

/** 동의 이력 한 줄. 이름과 아이디는 동의한 당시의 값이다. */
public record StplatAgreResponse(
        Long stplatAgreId,
        OffsetDateTime agreDt,
        String stplatNm,
        Integer verNo,
        boolean esntl,
        boolean agreed,
        String loginId,
        String userNm,
        String agreIp) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Collections.singletonList(PrvcSubject.label(userNm, loginId));
    }

    public static StplatAgreResponse from(StplatAgreVO vo) {
        return new StplatAgreResponse(vo.getStplatAgreId(), vo.getAgreDt(), vo.getStplatNm(), vo.getVerNo(),
                "Y".equals(vo.getEsntlYn()), "Y".equals(vo.getAgreYn()), vo.getLoginId(), vo.getUserNm(),
                vo.getAgreIp());
    }
}
