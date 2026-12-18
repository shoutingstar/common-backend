package com.ldh.backend.cmn.holiday.service;

import java.time.LocalDate;
import java.util.List;

import com.ldh.backend.cmn.holiday.dto.HolidayRequest;
import com.ldh.backend.cmn.holiday.dto.HolidayResponse;
import com.ldh.backend.cmn.holiday.dto.HolidaySyncResponse;

/**
 * 공휴일 관리 서비스 인터페이스.
 *
 * 조회는 로그인한 사용자 누구나 할 수 있다. 달력에 쉬는 날을 칠해야 하기 때문이다.
 * 등록·수정·삭제·동기화는 관리자만 할 수 있고, 그 확인은 구현체에서 한다.
 */
public interface EgovHolidayService {

    /** 달력용. 기간 안의 쉬는 날만 조회한다. */
    List<HolidayResponse> selectHolidays(LocalDate from, LocalDate to);

    /** 관리 화면용. 꺼 둔 휴일까지 조회한다. 관리자만. */
    List<HolidayResponse> selectHolidaysForManage(Long userId, LocalDate from, LocalDate to);

    HolidayResponse selectHoliday(Long hldyId);

    /** 휴일을 등록한다. 관리자만. 화면에서 넣는 것이므로 출처는 직접등록으로 둔다. */
    HolidayResponse insertHoliday(Long userId, HolidayRequest request);

    /** 휴일을 고친다. 관리자만. */
    HolidayResponse updateHoliday(Long userId, Long hldyId, HolidayRequest request);

    /** 휴일을 지운다. 관리자만. */
    void deleteHoliday(Long userId, Long hldyId);

    /** 공공데이터에서 그 해 법정공휴일을 받아 와 없는 것만 넣는다. 관리자만. */
    HolidaySyncResponse syncHolidays(Long userId, int year);

    /** 공공데이터 동기화를 쓸 수 있는 상태인지 (서비스키가 들어와 있는지). */
    boolean isSyncAvailable();
}
