package com.ldh.backend.cmn.accesshist.dto;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.accesshist.vo.PageAccessHistVO;

/** 페이지 접속이력 한 줄. 코드 옆의 이름(…Nm)은 화면과 엑셀이 같은 말을 쓰도록 서버가 붙여 준다. */
public record PageAccessHistResponse(
        Long pageAccessHistId,
        OffsetDateTime accessDt,
        String menuNm,
        String pageNm,
        String authCd,
        String authNm,
        String loginId,
        String userNm,
        String deptNm,
        String accessIp,
        String accessRsltCd,
        String accessRsltNm,
        String failRsn) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Collections.singletonList(PrvcSubject.label(userNm, loginId));
    }

    public static PageAccessHistResponse from(PageAccessHistVO hist) {
        return new PageAccessHistResponse(
                hist.getPageAccessHistId(),
                hist.getAccessDt(),
                hist.getMenuNm(),
                hist.getPageNm(),
                hist.getAuthCd(),
                hist.getAuthNm(),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getAccessIp(),
                hist.getAccessRsltCd(),
                AccessHistCode.rsltName(hist.getAccessRsltCd()),
                hist.getFailRsn());
    }
}
