package com.ldh.backend.cmn.authhist.util;

import java.util.List;

import com.ldh.backend.cmn.accesshist.util.AccessHistExcelColumn;
import com.ldh.backend.cmn.authhist.dto.AuthChgHistResponse;
import com.ldh.backend.cmn.authhist.dto.UseAplyHistResponse;

/** 접근권한 이력별 엑셀 열 구성. 화면 그리드(authHistColumns.tsx)와 같은 차례로 둔다. 순번은 AccessHistExcelWriter 가 붙인다. */
public final class AuthHistExcelColumns {

    private static final String GROUP_APLY = "이용 신청 정보";
    private static final String GROUP_APRV = "권한 승인 정보";
    private static final String GROUP_TARGET = "권한 변경 대상 정보";
    private static final String GROUP_MNGR = "권한 변경 관리자 정보";

    public static final List<AccessHistExcelColumn<UseAplyHistResponse>> USE_APLY = List.of(
            new AccessHistExcelColumn<>(GROUP_APLY, "신청 일시", 20, UseAplyHistResponse::aplyDt),
            new AccessHistExcelColumn<>(GROUP_APLY, "아이디", 16, UseAplyHistResponse::loginId),
            new AccessHistExcelColumn<>(GROUP_APLY, "이름", 12, UseAplyHistResponse::userNm),
            new AccessHistExcelColumn<>(GROUP_APLY, "부서명", 16, UseAplyHistResponse::deptNm),
            new AccessHistExcelColumn<>(GROUP_APLY, "담당 업무", 24, UseAplyHistResponse::chrgWork),
            new AccessHistExcelColumn<>(GROUP_APLY, "접속지 IP", 18, UseAplyHistResponse::aplyIp),
            new AccessHistExcelColumn<>(GROUP_APRV, "승인 일시", 20, UseAplyHistResponse::aprvDt),
            new AccessHistExcelColumn<>(GROUP_APRV, "승인 결과", 12, UseAplyHistResponse::aprvRsltNm),
            new AccessHistExcelColumn<>(GROUP_APRV, "신청 계정권한", 14, h -> h.aplyAuthNm() != null ? h.aplyAuthNm() : h.aplyAuthCd()),
            new AccessHistExcelColumn<>(GROUP_APRV, "신청 업무권한", 16, UseAplyHistResponse::aplyWorkAuthNm),
            new AccessHistExcelColumn<>(GROUP_APRV, "관리자 아이디", 16, UseAplyHistResponse::mngrLoginId),
            new AccessHistExcelColumn<>(GROUP_APRV, "관리자 이름", 14, UseAplyHistResponse::mngrNm),
            new AccessHistExcelColumn<>(GROUP_APRV, "처리 사유", 30, UseAplyHistResponse::prcsRsn),
            new AccessHistExcelColumn<>(GROUP_APRV, "접속지 IP", 18, UseAplyHistResponse::prcsIp));

    public static final List<AccessHistExcelColumn<AuthChgHistResponse>> AUTH_CHG = List.of(
            new AccessHistExcelColumn<>(GROUP_TARGET, "변경 일시", 20, AuthChgHistResponse::chgDt),
            new AccessHistExcelColumn<>(GROUP_TARGET, "변경 전 계정/업무권한", 26, AuthChgHistResponse::bfrAuth),
            new AccessHistExcelColumn<>(GROUP_TARGET, "변경 후 계정/업무권한", 26, AuthChgHistResponse::aftAuth),
            new AccessHistExcelColumn<>(GROUP_TARGET, "아이디", 16, AuthChgHistResponse::loginId),
            new AccessHistExcelColumn<>(GROUP_TARGET, "이름", 12, AuthChgHistResponse::userNm),
            new AccessHistExcelColumn<>(GROUP_TARGET, "부서명", 16, AuthChgHistResponse::deptNm),
            new AccessHistExcelColumn<>(GROUP_TARGET, "담당 업무", 24, AuthChgHistResponse::chrgWork),
            new AccessHistExcelColumn<>(GROUP_MNGR, "관리자 아이디", 16, AuthChgHistResponse::mngrLoginId),
            new AccessHistExcelColumn<>(GROUP_MNGR, "관리자 이름", 14, AuthChgHistResponse::mngrNm),
            new AccessHistExcelColumn<>(GROUP_MNGR, "처리 사유", 30, AuthChgHistResponse::prcsRsn),
            new AccessHistExcelColumn<>(GROUP_MNGR, "접속지 IP", 18, AuthChgHistResponse::prcsIp));

    private AuthHistExcelColumns() {
    }
}
