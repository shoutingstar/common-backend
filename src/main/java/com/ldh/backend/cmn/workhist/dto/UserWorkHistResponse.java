package com.ldh.backend.cmn.workhist.dto;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;
import com.ldh.backend.cmn.accesshist.util.PrvcSubject;
import com.ldh.backend.cmn.workhist.util.WorkHistCode;
import com.ldh.backend.cmn.workhist.vo.UserWorkHistVO;

/** 사용자 업무이력 한 줄. 코드 옆의 이름(…Nm)은 화면과 엑셀이 같은 말을 쓰도록 서버가 붙여 준다. */
public record UserWorkHistResponse(
        Long userWorkHistId,
        OffsetDateTime actvDt,
        String menuNm,
        String pageNm,
        String infoSeCd,
        String infoSeNm,
        String workTypeCd,
        String workTypeNm,
        String workCn,
        String authCd,
        String authNm,
        String loginId,
        String userNm,
        String deptNm,
        String accessIp) implements PrvcSubjectRow {

    @Override
    public List<String> prvcSubjects() {
        return Collections.singletonList(PrvcSubject.label(userNm, loginId));
    }

    public static UserWorkHistResponse from(UserWorkHistVO hist) {
        return new UserWorkHistResponse(
                hist.getUserWorkHistId(),
                hist.getActvDt(),
                hist.getMenuNm(),
                hist.getPageNm(),
                hist.getInfoSeCd(),
                WorkHistCode.infoName(hist.getInfoSeCd()),
                hist.getWorkTypeCd(),
                WorkHistCode.typeName(hist.getWorkTypeCd()),
                hist.getWorkCn(),
                hist.getAuthCd(),
                hist.getAuthNm(),
                hist.getLoginId(),
                hist.getUserNm(),
                hist.getDeptNm(),
                hist.getAccessIp());
    }
}
