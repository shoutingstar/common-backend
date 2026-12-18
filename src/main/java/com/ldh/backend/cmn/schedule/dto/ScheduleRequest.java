package com.ldh.backend.cmn.schedule.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 일정 등록·수정 요청.
 *
 * 등록자(userId)는 받지 않는다. 언제나 토큰에서 꺼낸 본인이다.
 * 본문에 넣어 보내도 그대로 버려지므로 남의 이름으로 일정을 만들 수 없다.
 */
public record ScheduleRequest(
        String schdlSeCd,

        @NotBlank(message = "일정명을 입력하세요.")
        @Size(max = 200, message = "일정명은 200자까지 입력할 수 있습니다.") String schdlNm,

        @Size(max = 2000, message = "일정내용은 2000자까지 입력할 수 있습니다.") String schdlCn,

        @Size(max = 200, message = "일정장소는 200자까지 입력할 수 있습니다.") String schdlPlace,

        @NotNull(message = "시작일자를 입력하세요.")
        @JsonFormat(pattern = "yyyy-MM-dd") LocalDate bgnDe,

        @NotNull(message = "종료일자를 입력하세요.")
        @JsonFormat(pattern = "yyyy-MM-dd") LocalDate endDe,

        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$",
                message = "시작시각을 HH:MM 으로 입력하세요.") String bgnTm,

        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$",
                message = "종료시각을 HH:MM 으로 입력하세요.") String endTm,

        String aldayYn,

        String useYn) {

    /** 종일 일정인지. 지정하지 않으면 시각을 쓰는 일정으로 본다. */
    public boolean isAllDay() {
        return "Y".equals(aldayYn);
    }

    /** 사용여부를 지정하지 않으면 사용으로 둔다. */
    public String useYnOrDefault() {
        return "N".equals(useYn) ? "N" : "Y";
    }
}
