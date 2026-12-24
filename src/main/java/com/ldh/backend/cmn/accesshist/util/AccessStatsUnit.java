package com.ldh.backend.cmn.accesshist.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.IntStream;

import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 접속통계를 묶는 단위.
 *
 * 구간 이름은 AccessStatsDAO.xml 의 TO_CHAR 형식과 같아야 한다. 어긋나면 그 구간이 0 으로 나온다.
 */
public enum AccessStatsUnit {

    /** 일별 '2026-12-24' */
    DAY {
        @Override
        public List<String> labels(LocalDate from, LocalDate to) {
            if (ChronoUnit.DAYS.between(from, to) >= MAX_DAYS) {
                throw new BadRequestException("일별 통계는 1년까지 볼 수 있습니다. 기간을 좁히거나 월별로 조회하세요.");
            }
            return from.datesUntil(to.plusDays(1)).map(LocalDate::toString).toList();
        }
    },
    /** 월별 '2026-12' */
    MONTH {
        @Override
        public List<String> labels(LocalDate from, LocalDate to) {
            YearMonth first = YearMonth.from(from);
            long months = ChronoUnit.MONTHS.between(first, YearMonth.from(to)) + 1;
            if (months > MAX_MONTHS) {
                throw new BadRequestException("월별 통계는 10년까지 볼 수 있습니다. 기간을 좁혀 주세요.");
            }
            return IntStream.range(0, (int) months).mapToObj(i -> first.plusMonths(i).toString()).toList();
        }
    },
    /** 시간대별 '09시'. 기간 안의 모든 날을 합친다. */
    HOUR {
        @Override
        public List<String> labels(LocalDate from, LocalDate to) {
            return IntStream.range(0, 24).mapToObj("%02d시"::formatted).toList();
        }
    };

    private static final int MAX_DAYS = 366;
    private static final int MAX_MONTHS = 120;

    /** 기간 안의 모든 구간. 기록이 없는 구간도 빠뜨리지 않는다. 너무 길면 400. */
    public abstract List<String> labels(LocalDate from, LocalDate to);
}
