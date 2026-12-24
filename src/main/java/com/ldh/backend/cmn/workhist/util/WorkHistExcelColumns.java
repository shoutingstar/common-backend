package com.ldh.backend.cmn.workhist.util;

import java.util.List;

import com.ldh.backend.cmn.accesshist.util.AccessHistExcelColumn;
import com.ldh.backend.cmn.workhist.dto.AdminWorkHistResponse;
import com.ldh.backend.cmn.workhist.dto.UserWorkHistResponse;

/** 업무 이력별 엑셀 열 구성. 화면 그리드(workHistColumns.tsx)와 같은 차례로 둔다. 순번은 AccessHistExcelWriter 가 붙인다. */
public final class WorkHistExcelColumns {

    public static final List<AccessHistExcelColumn<UserWorkHistResponse>> USER = List.of(
            AccessHistExcelColumn.of("활동 일시", 20, UserWorkHistResponse::actvDt),
            AccessHistExcelColumn.of("활동 메뉴", 28, UserWorkHistResponse::menuNm),
            AccessHistExcelColumn.of("활동 페이지", 18, UserWorkHistResponse::pageNm),
            AccessHistExcelColumn.of("활동 정보 구분", 16, UserWorkHistResponse::infoSeNm),
            AccessHistExcelColumn.of("사용자 업무 유형", 18, UserWorkHistResponse::workTypeNm),
            AccessHistExcelColumn.of("업무 내용", 50, UserWorkHistResponse::workCn),
            AccessHistExcelColumn.of("계정권한", 12, h -> h.authNm() != null ? h.authNm() : h.authCd()),
            AccessHistExcelColumn.of("아이디", 16, UserWorkHistResponse::loginId),
            AccessHistExcelColumn.of("이름", 12, UserWorkHistResponse::userNm),
            AccessHistExcelColumn.of("부서명", 16, UserWorkHistResponse::deptNm),
            AccessHistExcelColumn.of("접속지 IP", 18, UserWorkHistResponse::accessIp));

    public static final List<AccessHistExcelColumn<AdminWorkHistResponse>> ADMIN = List.of(
            AccessHistExcelColumn.of("활동 일시", 20, AdminWorkHistResponse::actvDt),
            AccessHistExcelColumn.of("활동 메뉴", 28, AdminWorkHistResponse::menuNm),
            AccessHistExcelColumn.of("활동 페이지", 18, AdminWorkHistResponse::pageNm),
            AccessHistExcelColumn.of("활동 정보 구분", 16, AdminWorkHistResponse::infoSeNm),
            AccessHistExcelColumn.of("관리자 업무 유형", 18, AdminWorkHistResponse::workTypeNm),
            AccessHistExcelColumn.of("업무 내용", 50, AdminWorkHistResponse::workCn),
            AccessHistExcelColumn.of("관리자 아이디", 16, AdminWorkHistResponse::loginId),
            AccessHistExcelColumn.of("관리자 이름", 14, AdminWorkHistResponse::userNm),
            AccessHistExcelColumn.of("부서명", 16, AdminWorkHistResponse::deptNm),
            AccessHistExcelColumn.of("접속지 IP", 18, AdminWorkHistResponse::accessIp),
            AccessHistExcelColumn.of("처리 결과", 12, AdminWorkHistResponse::prcsRsltNm),
            AccessHistExcelColumn.of("실패 사유", 30, AdminWorkHistResponse::failRsn));

    private WorkHistExcelColumns() {
    }
}
