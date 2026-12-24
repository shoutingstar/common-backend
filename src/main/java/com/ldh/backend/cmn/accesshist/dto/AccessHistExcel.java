package com.ldh.backend.cmn.accesshist.dto;

import java.util.Set;

/**
 * 만들어진 엑셀과, 개인정보 접속이력에 적을 내용.
 *
 * @param rowCount 담긴 줄 수. 처리건수로 쓴다
 * @param subjects 담긴 사람들. 처리 대상자로 쓴다
 */
public record AccessHistExcel(byte[] content, int rowCount, Set<String> subjects) {
}
