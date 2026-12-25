package com.ldh.backend.cmn.accesshist.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 이력 조회 조건. 로그인·페이지·개인정보 이력이 함께 쓴다.
 *
 * 기간은 날짜로 받는다. 시작일 00:00:00 부터 종료일 23:59:59 까지로 넓혀서 쓴다.
 * 권한·결과는 비워 두면 가리지 않는다.
 * 결과(rslt)가 가리키는 것은 로그인 이력은 로그인결과, 페이지는 접속결과, 개인정보는 처리결과다.
 */
public record AccessHistSearchRequest(
        LocalDate fromDe,
        LocalDate toDe,
        String authCd,
        String rslt,
        Integer page,
        Integer size) {

    /** 한 쪽에 보여 줄 기본 건수. */
    public static final int DEFAULT_SIZE = 10;
    /** 한 번에 가져올 수 있는 최대 건수. 더 달라고 해도 이만큼만 준다. */
    public static final int MAX_SIZE = 200;

    public int pageOrFirst() {
        return page == null || page < 1 ? 1 : page;
    }

    public int sizeOrDefault() {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    public int offset() {
        return (pageOrFirst() - 1) * sizeOrDefault();
    }

    /** SQL 에 넣을 권한코드. 비었으면 null 이라 조건에서 빠진다. */
    public String authCdOrNull() {
        return authCd == null || authCd.isBlank() ? null : authCd;
    }

    /**
     * SQL 에 넣을 결과코드.
     * '전체'(ALL) 거나 알 수 없는 값이면 null 이라 조건에서 빠진다.
     */
    public String rsltCdOrNull() {
        return AccessHistCode.isSearchable(rslt) ? rslt : null;
    }

    /** 시작일이 종료일보다 뒤면 조회해 봐야 0 건이다. 미리 알려 준다. */
    public void checkPeriod() {
        if (fromDe != null && toDe != null && fromDe.isAfter(toDe)) {
            throw new BadRequestException("시작일이 종료일보다 뒤입니다.");
        }
    }

    /** 시작일 00:00:00 부터. 날짜를 안 주면 아래쪽 경계를 두지 않는다. */
    public OffsetDateTime fromDt() {
        return fromDe == null ? null : fromDe.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    /** 종료일 23:59:59.999999999 까지. 종료일 당일 기록이 빠지지 않게 하려는 것이다. */
    public OffsetDateTime toDt() {
        return toDe == null ? null : toDe.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault())
                .toOffsetDateTime();
    }
}
