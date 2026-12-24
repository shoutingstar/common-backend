package com.ldh.backend.cmn.workhist.dto;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;
import com.ldh.backend.cmn.workhist.vo.AdminWorkHistVO;

/** 관리자 업무이력 한 줄. 코드 옆의 이름(…Nm)은 화면과 엑셀이 같은 말을 쓰도록 서버가 붙여 준다. */
public record AdminWorkHistResponse(
        Long adminWorkHistId,
        OffsetDateTime actvDt,
        String menuNm,
        String pageNm,
        String infoSeCd,
        String infoSeNm,
        String workTypeCd,
        String workTypeNm,
        String workCn,
        String loginId,
        String userNm,
        String deptNm,
        String accessIp,
        String trgtInfo,
        String prcsRsltCd,
        String prcsRsltNm,
        String failRsn) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Arrays.asList(PrvcSubject.label(userNm, loginId), trgtInfo);
    }

    public static AdminWorkHistResponse from(AdminWorkHistVO hist) {
        return new AdminWorkHistResponse(
                hist.getAdminWorkHistId(),
                hist.getActvDt(),
                hist.getMenuNm(),
                hist.getPageNm(),
                hist.getInfoSeCd(),
                WorkHistCode.infoName(hist.getInfoSeCd()),
                hist.getWorkTypeCd(),
                WorkHistCode.typeName(hist.getWorkTypeCd()),
                hist.getWorkCn(),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getAccessIp(),
                hist.getTrgtInfo(),
                hist.getPrcsRsltCd(),
                AccessHistCode.rsltName(hist.getPrcsRsltCd()),
                hist.getFailRsn());
    }
}
