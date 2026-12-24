package com.ldh.backend.cmn.accesshist.dto;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.accesshist.vo.PrvcAccessHistVO;

/** 개인정보 접속이력 한 줄. 코드 옆의 이름(…Nm)은 화면과 엑셀이 같은 말을 쓰도록 서버가 붙여 준다. */
public record PrvcAccessHistResponse(
        Long prvcAccessHistId,
        OffsetDateTime accessDt,
        String menuNm,
        String pageNm,
        String accessRsltCd,
        String accessRsltNm,
        String authCd,
        String authNm,
        String loginId,
        String userNm,
        String deptNm,
        String accessIp,
        String prcsTypeCd,
        String prcsTypeNm,
        Integer prcsCnt,
        /** 처리 대상자. '홍길동(hong)' 모양이고, 남기지 못한 건은 빈 목록이다. */
        List<String> trgtList,
        String prcsRsltCd,
        String prcsRsltNm,
        String failRsn) implements PrvcSubjectRow {

    /** 접속자뿐 아니라 이 줄에 적힌 처리 대상자의 이름도 함께 보이는 것이다. */
    @Override
    public List<String> prvcSubjects() {
        List<String> subjects = new ArrayList<>(trgtList);
        subjects.add(0, PrvcSubject.label(userNm, loginId));
        return subjects;
    }

    public static PrvcAccessHistResponse from(PrvcAccessHistVO hist) {
        return new PrvcAccessHistResponse(
                hist.getPrvcAccessHistId(),
                hist.getAccessDt(),
                hist.getMenuNm(),
                hist.getPageNm(),
                hist.getAccessRsltCd(),
                AccessHistCode.rsltName(hist.getAccessRsltCd()),
                hist.getAuthCd(),
                hist.getAuthNm(),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getAccessIp(),
                hist.getPrcsTypeCd(),
                AccessHistCode.prcsTypeName(hist.getPrcsTypeCd()),
                hist.getPrcsCnt(),
                PrvcSubject.split(hist.getTrgtInfo()),
                hist.getPrcsRsltCd(),
                AccessHistCode.rsltName(hist.getPrcsRsltCd()),
                hist.getFailRsn());
    }
}
