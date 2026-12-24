package com.ldh.backend.cmn.stplat.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 약관 등록·수정 요청. 버전 번호는 서버가 매긴다.
 *
 * @param frstStplatId 새 버전을 더할 약관(그 약관의 첫 버전 번호). 새 약관이면 null. 수정할 때는 쓰지 않는다.
 * @param esntl        동의해야만 이용할 수 있는 필수 약관인지
 * @param aplcDe       시행일. 이날부터 고칠 수 없다.
 */
public record StplatRequest(
        Long frstStplatId,

        @NotBlank(message = "약관명을 입력하세요.")
        @Size(max = 100, message = "약관명은 100자까지 입력할 수 있습니다.")
        String stplatNm,

        @NotBlank(message = "내용을 입력하세요.")
        @Size(max = 30000, message = "내용은 30,000자까지 입력할 수 있습니다.")
        String stplatCn,

        boolean esntl,

        @NotNull(message = "시행일을 입력하세요.")
        LocalDate aplcDe) {
}
