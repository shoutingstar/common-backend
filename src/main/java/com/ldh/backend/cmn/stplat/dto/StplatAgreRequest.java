package com.ldh.backend.cmn.stplat.dto;

import java.util.List;

/** 약관 동의 요청. 누가 동의했는지는 받지 않는다. 언제나 토큰에서 꺼낸 본인이다. */
public record StplatAgreRequest(List<Long> agreedStplatIds) {
}
