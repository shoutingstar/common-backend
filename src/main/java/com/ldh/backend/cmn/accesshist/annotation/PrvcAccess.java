package com.ldh.backend.cmn.accesshist.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 다른 사람의 개인정보를 다루는 API 에 붙인다. 붙이면 PrvcAccessInterceptor 가 개인정보 접속이력을 남긴다.
 *
 * 목록·엑셀처럼 여러 명을 다루면 컨트롤러에서 PrvcAccessContext.record 로 건수와 대상자를 알려 준다.
 * 한 명만 다루면 경로에 {userId} 를 둔다. 그 사용자를 대상자로 적고 건수는 1 로 본다.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PrvcAccess {

    /** 이 API 를 쓰는 화면의 경로 (cmn_program.program_url). 메뉴·페이지 이름을 찾는 데 쓴다. */
    String pageUrl();

    /** 처리유형. AccessHistCode 의 PRCS_ 로 시작하는 값. */
    String type();
}
