package com.ldh.backend.cmn.holiday.service;

import java.util.List;

import com.ldh.backend.cmn.holiday.dto.PublicHoliday;

/**
 * 법정공휴일을 밖에서 받아 오는 통로.
 *
 * 설·추석은 음력이라 해마다 날짜가 달라진다. 코드에 박아 둘 수 없어 외부에서 받아 온다.
 * 구현체는 공공데이터포털 특일정보를 쓰는 {@code DataGoKrHolidayClient} 하나다.
 * 테스트는 이 인터페이스를 대신 끼워 네트워크 없이 돈다.
 */
public interface PublicHolidayClient {

    /** 해당 연도의 법정공휴일 목록. 서비스키가 없으면 BadRequestException 을 던진다. */
    List<PublicHoliday> fetch(int year);

    /** 서비스키가 들어와 있는지. 화면에 동기화 버튼을 열어 줄지 판단하는 데 쓴다. */
    boolean isConfigured();
}
