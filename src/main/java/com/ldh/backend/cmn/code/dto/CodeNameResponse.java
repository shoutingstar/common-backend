package com.ldh.backend.cmn.code.dto;

/** 선택란에 늘어놓을 상세코드 하나. 일반 사용자에게도 내려가므로 코드와 이름만 담는다. */
public record CodeNameResponse(String dtlCd, String dtlNm) {
}
