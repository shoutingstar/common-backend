package com.ldh.backend.cmn.accesshist.util;

import java.util.function.Function;

/**
 * 엑셀 열 하나.
 *
 * @param group  윗줄에 묶어 보여 줄 이름. 묶지 않으면 null
 * @param width  열 너비(글자 수 기준)
 * @param value  한 줄에서 값을 꺼내는 방법. 일시·숫자·문자열을 돌려줄 수 있다
 */
public record AccessHistExcelColumn<T>(String group, String header, int width, Function<T, Object> value) {

    public static <T> AccessHistExcelColumn<T> of(String header, int width, Function<T, Object> value) {
        return new AccessHistExcelColumn<>(null, header, width, value);
    }
}
