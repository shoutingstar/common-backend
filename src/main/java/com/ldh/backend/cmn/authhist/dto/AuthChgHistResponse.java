package com.ldh.backend.cmn.authhist.dto;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.authhist.util.AuthHistCode;
import com.ldh.backend.cmn.authhist.vo.AuthChgHistVO;

/** 권한변경이력 한 줄. */
public record AuthChgHistResponse(
        Long authChgHistId,
        OffsetDateTime chgDt,
        /** 변경 전 권한. '일반사용자 / 인사담당' */
        String bfrAuth,
        /** 변경 후 권한 */
        String aftAuth,
        String loginId,
        String userNm,
        String deptNm,
        String chrgWork,
        String mngrLoginId,
        String mngrNm,
        String prcsRsn,
        String prcsIp) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Arrays.asList(PrvcSubject.label(userNm, loginId), PrvcSubject.label(mngrNm, mngrLoginId));
    }

    public static AuthChgHistResponse from(AuthChgHistVO hist) {
        return new AuthChgHistResponse(
                hist.getAuthChgHistId(),
                hist.getChgDt(),
                AuthHistCode.authLabel(hist.getBfrAuthNm(), hist.getBfrAuthCd(), hist.getBfrWorkAuthNm()),
                AuthHistCode.authLabel(hist.getAftAuthNm(), hist.getAftAuthCd(), hist.getAftWorkAuthNm()),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getChrgWork(),
                hist.getMngrLoginId(),
                hist.getMngrNm(),
                hist.getPrcsRsn(),
                hist.getPrcsIp());
    }
}
