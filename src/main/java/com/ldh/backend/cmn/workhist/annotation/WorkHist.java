package com.ldh.backend.cmn.workhist.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 등록·수정·삭제·다운로드 API 에 붙인다. 붙이면 WorkHistInterceptor 가 업무 이력을 남긴다.
 *
 * pageUrl 이 /system/ 아래면 관리자 업무, 아니면 사용자 업무다.
 * 무엇을 어떻게 바꿨는지는 서비스에서 WorkHistContext.detail 로 알려 준다.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface WorkHist {

    /** 이 API 를 쓰는 화면의 경로 (cmn_program.program_url). 메뉴·페이지 이름을 찾는 데 쓴다. */
    String pageUrl();

    /** 활동정보구분. WorkHistCode 의 INFO_ 로 시작하는 값. */
    String info();

    /** 업무유형. WorkHistCode 의 TYPE_ 로 시작하는 값. */
    String type();

    /** 업무내용의 앞머리. '부서 등록' 처럼 적는다. */
    String work();
}
