package com.ldh.backend.cmn.accesshist.dto;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.accesshist.vo.AccessHistVO;

/** 접속이력 한 줄. 그리드 헤더 차례와 같게 두었다. */
public record AccessHistResponse(
        Long accessHistId,
        OffsetDateTime loginDt,
        OffsetDateTime logoutDt,
        String authCd,
        /** 권한명(관리자 등). 화면과 엑셀이 같은 말을 쓰도록 서버가 붙여 준다. */
        String authNm,
        String loginId,
        String userNm,
        String deptNm,
        String accessIp,
        String loginRsltCd,
        /** '성공' / '실패'. 화면과 엑셀이 같은 말을 쓰도록 서버가 붙여 준다. */
        String loginRsltNm,
        String vrfcStepCd,
        /** '1차 인증' / '2차 인증' */
        String vrfcStepNm,
        String failRsn) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Collections.singletonList(PrvcSubject.label(userNm, loginId));
    }

    public static AccessHistResponse from(AccessHistVO hist) {
        return new AccessHistResponse(
                hist.getAccessHistId(),
                hist.getLoginDt(),
                hist.getLogoutDt(),
                hist.getAuthCd(),
                hist.getAuthNm(),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getAccessIp(),
                hist.getLoginRsltCd(),
                AccessHistCode.rsltName(hist.getLoginRsltCd()),
                hist.getVrfcStepCd(),
                AccessHistCode.stepName(hist.getVrfcStepCd()),
                hist.getFailRsn());
    }
}
