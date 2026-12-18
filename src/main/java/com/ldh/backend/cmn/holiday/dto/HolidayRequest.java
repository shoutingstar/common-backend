package com.ldh.backend.cmn.holiday.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 공휴일 등록·수정 요청. */
public record HolidayRequest(
        @NotNull(message = "휴일일자를 입력하세요.")
        @JsonFormat(pattern = "yyyy-MM-dd") LocalDate hldyDe,

        @NotBlank(message = "휴일명을 입력하세요.")
        @Size(max = 100, message = "휴일명은 100자까지 입력할 수 있습니다.") String hldyNm,

        String hldySeCd,

        @Size(max = 300, message = "휴일설명은 300자까지 입력할 수 있습니다.") String hldyDc,

        String useYn) {

    /** 사용여부를 지정하지 않으면 사용으로 둔다. */
    public String useYnOrDefault() {
        return "N".equals(useYn) ? "N" : "Y";
    }
}
