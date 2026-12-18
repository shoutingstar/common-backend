package com.ldh.backend.cmn.schedule.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.ldh.backend.cmn.schedule.util.ScheduleCode;
import com.ldh.backend.cmn.schedule.vo.ScheduleVO;

/**
 * 일정 응답.
 *
 * editable 은 서버가 판정해서 내려 준다. 화면이 권한을 따로 계산하면
 * 서버와 어긋날 수 있고, 어긋나면 눌러 봐야 거절당하는 버튼이 생긴다.
 */
public record ScheduleResponse(
        Long schdlId,
        String schdlSeCd,
        String schdlSeNm,
        Long userId,
        String userNm,
        String schdlNm,
        String schdlCn,
        String schdlPlace,
        LocalDate bgnDe,
        LocalDate endDe,
        String bgnTm,
        String endTm,
        String aldayYn,
        String useYn,
        boolean mine,
        boolean editable,
        OffsetDateTime regDt,
        OffsetDateTime updDt) {

    public static ScheduleResponse from(ScheduleVO schedule, Long viewerId, boolean viewerIsAdmin) {
        boolean mine = schedule.getUserId() != null && schedule.getUserId().equals(viewerId);
        boolean company = ScheduleCode.SE_COMPANY.equals(schedule.getSchdlSeCd());
        // 전사공용은 관리자만, 개인일정은 올린 본인만 고칠 수 있다.
        boolean editable = company ? viewerIsAdmin : mine;

        return new ScheduleResponse(
                schedule.getSchdlId(),
                schedule.getSchdlSeCd(),
                ScheduleCode.seName(schedule.getSchdlSeCd()),
                schedule.getUserId(),
                schedule.getUserNm(),
                schedule.getSchdlNm(),
                schedule.getSchdlCn(),
                schedule.getSchdlPlace(),
                schedule.getBgnDe(),
                schedule.getEndDe(),
                schedule.getBgnTm(),
                schedule.getEndTm(),
                schedule.getAldayYn(),
                schedule.getUseYn(),
                mine,
                editable,
                schedule.getRegDt(),
                schedule.getUpdDt());
    }
}
