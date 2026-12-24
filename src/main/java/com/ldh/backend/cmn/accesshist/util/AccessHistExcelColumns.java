package com.ldh.backend.cmn.accesshist.util;

import java.util.List;

import com.ldh.backend.cmn.accesshist.dto.AccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.AccessStatsRow;
import com.ldh.backend.cmn.accesshist.dto.PageAccessHistResponse;
import com.ldh.backend.cmn.accesshist.dto.PageStatsRow;
import com.ldh.backend.cmn.accesshist.dto.PrvcAccessHistResponse;

/** 이력별 엑셀 열 구성. 화면 그리드와 같은 차례로 둔다. 순번은 AccessHistExcelWriter 가 붙인다. */
public final class AccessHistExcelColumns {

    private static final String GROUP_MENU = "접속 메뉴 정보";
    private static final String GROUP_USER = "접속자 정보";
    private static final String GROUP_PRCS = "개인정보 처리 정보";

    /** 엑셀 한 칸에는 32,767자까지만 들어간다. "외 N명" 을 붙일 자리를 남긴다. */
    private static final int CELL_MAX_LENGTH = 32_000;

    public static final List<AccessHistExcelColumn<AccessHistResponse>> LOGIN = List.of(
            AccessHistExcelColumn.of("로그인 일시", 20, AccessHistResponse::loginDt),
            AccessHistExcelColumn.of("로그아웃 일시", 20, AccessHistResponse::logoutDt),
            AccessHistExcelColumn.of("계정권한", 12, h -> nameOrCode(h.authNm(), h.authCd())),
            AccessHistExcelColumn.of("아이디", 16, AccessHistResponse::loginId),
            AccessHistExcelColumn.of("이름", 12, AccessHistResponse::userNm),
            AccessHistExcelColumn.of("부서명", 16, AccessHistResponse::deptNm),
            AccessHistExcelColumn.of("접속지 IP", 18, AccessHistResponse::accessIp),
            AccessHistExcelColumn.of("로그인 결과", 12, AccessHistResponse::loginRsltNm),
            AccessHistExcelColumn.of("인증 단계", 12, AccessHistResponse::vrfcStepNm),
            AccessHistExcelColumn.of("실패 사유", 30, AccessHistResponse::failRsn));

    public static final List<AccessHistExcelColumn<PageAccessHistResponse>> PAGE = List.of(
            AccessHistExcelColumn.of("접속 일시", 20, PageAccessHistResponse::accessDt),
            AccessHistExcelColumn.of("접속 메뉴", 28, PageAccessHistResponse::menuNm),
            AccessHistExcelColumn.of("페이지명", 18, PageAccessHistResponse::pageNm),
            AccessHistExcelColumn.of("계정권한", 12, h -> nameOrCode(h.authNm(), h.authCd())),
            AccessHistExcelColumn.of("아이디", 16, PageAccessHistResponse::loginId),
            AccessHistExcelColumn.of("이름", 12, PageAccessHistResponse::userNm),
            AccessHistExcelColumn.of("부서명", 16, PageAccessHistResponse::deptNm),
            AccessHistExcelColumn.of("접속지 IP", 18, PageAccessHistResponse::accessIp),
            AccessHistExcelColumn.of("접속 결과", 12, PageAccessHistResponse::accessRsltNm),
            AccessHistExcelColumn.of("실패 사유", 30, PageAccessHistResponse::failRsn));

    public static final List<AccessHistExcelColumn<PrvcAccessHistResponse>> PRVC = List.of(
            new AccessHistExcelColumn<>(GROUP_MENU, "접속 일시", 20, PrvcAccessHistResponse::accessDt),
            new AccessHistExcelColumn<>(GROUP_MENU, "접속 메뉴", 28, PrvcAccessHistResponse::menuNm),
            new AccessHistExcelColumn<>(GROUP_MENU, "페이지명", 18, PrvcAccessHistResponse::pageNm),
            new AccessHistExcelColumn<>(GROUP_MENU, "접속 결과", 12, PrvcAccessHistResponse::accessRsltNm),
            new AccessHistExcelColumn<>(GROUP_USER, "계정권한", 12, h -> nameOrCode(h.authNm(), h.authCd())),
            new AccessHistExcelColumn<>(GROUP_USER, "아이디", 16, PrvcAccessHistResponse::loginId),
            new AccessHistExcelColumn<>(GROUP_USER, "이름", 12, PrvcAccessHistResponse::userNm),
            new AccessHistExcelColumn<>(GROUP_USER, "부서명", 16, PrvcAccessHistResponse::deptNm),
            new AccessHistExcelColumn<>(GROUP_USER, "접속지 IP", 18, PrvcAccessHistResponse::accessIp),
            new AccessHistExcelColumn<>(GROUP_PRCS, "처리 유형", 12, PrvcAccessHistResponse::prcsTypeNm),
            new AccessHistExcelColumn<>(GROUP_PRCS, "처리건수", 10, PrvcAccessHistResponse::prcsCnt),
            new AccessHistExcelColumn<>(GROUP_PRCS, "처리 대상자", 40,
                    h -> PrvcSubject.summary(h.trgtList(), CELL_MAX_LENGTH)),
            new AccessHistExcelColumn<>(GROUP_PRCS, "처리 결과", 12, PrvcAccessHistResponse::prcsRsltNm),
            new AccessHistExcelColumn<>(GROUP_PRCS, "실패 사유", 30, PrvcAccessHistResponse::failRsn));

    public static final List<AccessHistExcelColumn<AccessStatsRow>> LOGIN_STATS = List.of(
            AccessHistExcelColumn.of("구간", 14, AccessStatsRow::label),
            AccessHistExcelColumn.of("로그인 성공", 12, AccessStatsRow::successCnt),
            AccessHistExcelColumn.of("로그인 실패", 12, AccessStatsRow::failCnt),
            AccessHistExcelColumn.of("접속자 수", 12, AccessStatsRow::userCnt));

    public static final List<AccessHistExcelColumn<PageStatsRow>> PAGE_STATS = List.of(
            AccessHistExcelColumn.of("페이지명", 20, PageStatsRow::pageNm),
            AccessHistExcelColumn.of("메뉴", 28, PageStatsRow::menuNm),
            AccessHistExcelColumn.of("이용 횟수", 12, PageStatsRow::accessCnt),
            AccessHistExcelColumn.of("이용자 수", 12, PageStatsRow::userCnt),
            AccessHistExcelColumn.of("접근 거부", 12, PageStatsRow::denyCnt));

    private AccessHistExcelColumns() {
    }

    /** 권한명이 비어 있으면 코드라도 보여 준다. 빈칸보다는 낫다. */
    private static String nameOrCode(String name, String code) {
        return name != null && !name.isBlank() ? name : code;
    }
}
