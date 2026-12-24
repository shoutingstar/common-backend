package com.ldh.backend.cmn.accesshist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 화면이 열렸다는 알림. 경로만 받는다.
 * 누가 열었는지, 권한이 있는지, 메뉴·페이지 이름이 무엇인지는 화면 말을 믿지 않고 서버가 정한다.
 */
public record PageAccessRequest(
        @NotBlank(message = "페이지 경로가 없습니다.")
        @Size(max = 200, message = "페이지 경로가 너무 깁니다.")
        @Pattern(regexp = "/[^\\s?#]*", message = "페이지 경로가 올바르지 않습니다.")
        String pageUrl) {
}
