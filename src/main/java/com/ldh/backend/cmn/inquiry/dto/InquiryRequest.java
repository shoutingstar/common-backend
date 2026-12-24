package com.ldh.backend.cmn.inquiry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 문의 등록·수정 요청. 첨부 이미지는 따로 파일로 받는다.
 * 누가 썼는지는 토큰으로 정하므로 여기에 두지 않는다.
 *
 * @param removeImage 수정할 때 붙어 있던 이미지를 뗄지. 새 이미지를 함께 보내면 바꾸는 것이라 쓰지 않는다.
 */
public record InquiryRequest(
        @NotBlank(message = "제목을 입력하세요.")
        @Size(max = 200, message = "제목은 200자까지 입력할 수 있습니다.")
        String inqrySj,

        @NotBlank(message = "내용을 입력하세요.")
        @Size(max = 2000, message = "내용은 2000자까지 입력할 수 있습니다.")
        String inqryCn,

        boolean removeImage) {
}
