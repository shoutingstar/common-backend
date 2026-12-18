package com.ldh.backend.cmn.schedule.service;

import java.time.LocalDate;
import java.util.List;

import com.ldh.backend.cmn.schedule.dto.ScheduleRequest;
import com.ldh.backend.cmn.schedule.dto.ScheduleResponse;

/**
 * 일정 관리 서비스 인터페이스.
 *
 * 다루는 대상은 언제나 토큰에서 꺼낸 본인 기준이다.
 * 개인일정은 올린 사람만, 전사공용일정은 관리자만 고치고 지울 수 있다.
 */
public interface EgovScheduleService {

    /** 기간에 걸쳐 있는 일정 (내 개인일정 + 전사공용일정). */
    List<ScheduleResponse> selectSchedules(Long userId, LocalDate from, LocalDate to);

    /** 일정 한 건. 볼 수 있는 일정이 아니면 404 로 막는다. */
    ScheduleResponse selectSchedule(Long userId, Long schdlId);

    ScheduleResponse insertSchedule(Long userId, ScheduleRequest request);

    ScheduleResponse updateSchedule(Long userId, Long schdlId, ScheduleRequest request);

    void deleteSchedule(Long userId, Long schdlId);
}
