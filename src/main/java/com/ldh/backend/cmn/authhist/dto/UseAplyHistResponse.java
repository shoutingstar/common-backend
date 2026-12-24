package com.ldh.backend.cmn.authhist.dto;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.authhist.util.AuthHistCode;
import com.ldh.backend.cmn.authhist.vo.UseAplyHistVO;

/** 이용신청이력 한 줄. 처리 전이면 승인 정보가 null 이다. */
public record UseAplyHistResponse(
        Long useAplyHistId,
        OffsetDateTime aplyDt,
        String loginId,
        String userNm,
        String deptNm,
        String chrgWork,
        String aplyIp,
        OffsetDateTime aprvDt,
        String aprvRsltCd,
        String aprvRsltNm,
        String aplyAuthCd,
        String aplyAuthNm,
        String aplyWorkAuthNm,
        String mngrLoginId,
        String mngrNm,
        String prcsRsn,
        String prcsIp) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Arrays.asList(PrvcSubject.label(userNm, loginId), PrvcSubject.label(mngrNm, mngrLoginId));
    }

    public static UseAplyHistResponse from(UseAplyHistVO hist) {
        return new UseAplyHistResponse(
                hist.getUseAplyHistId(),
                hist.getAplyDt(),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getChrgWork(),
                hist.getAplyIp(),
                hist.getAprvDt(),
                hist.getAprvRsltCd(),
                AuthHistCode.aprvName(hist.getAprvRsltCd()),
                hist.getAplyAuthCd(),
                hist.getAplyAuthNm(),
                hist.getAplyWorkAuthNm(),
                hist.getMngrLoginId(),
                hist.getMngrNm(),
                hist.getPrcsRsn(),
                hist.getPrcsIp());
    }
}
