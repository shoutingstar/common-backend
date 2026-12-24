package com.ldh.backend.cmn.workhist.util;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * 서비스가 이번 요청에서 한 일을 WorkHistInterceptor 에 알려 주는 자리.
 *
 * 바뀌기 전 값은 서비스만 알기 때문에 서비스에서 부른다. 여러 번 부르면 마지막 것이 남는다.
 * 실패도 이력에 남으므로, 대상을 알게 되면 거절하는 검사보다 먼저 불러 둔다.
 * 요청 없이 부르면(단위 테스트 등) 아무 일도 하지 않는다.
 *
 * 비밀번호·연락처·주소의 값과 개인일정의 제목은 넘기지 않는다. 이력은 관리자가 본다.
 */
public final class WorkHistContext {

    public static final String DETAIL_ATTRIBUTE = WorkHistContext.class.getName() + ".DETAIL";
    public static final String TARGET_ATTRIBUTE = WorkHistContext.class.getName() + ".TARGET";

    private WorkHistContext() {
    }

    /** 무엇을 다뤘는지. '개발팀(DEV)' 처럼 적으면 '부서 등록: 개발팀(DEV)' 로 남는다. */
    public static void detail(String detail) {
        set(DETAIL_ATTRIBUTE, detail);
    }

    /** 다른 사용자를 다룬 일이면 그 사용자. PrvcSubject.label 로 만든 값 */
    public static void target(String label) {
        set(TARGET_ATTRIBUTE, label);
    }

    /** '개발팀(DEV)' */
    public static String label(String name, String code) {
        return name + "(" + code + ")";
    }

    /** 바뀌었으면 '앞 → 뒤', 그대로면 그 값만. 빈 값은 '없음' 으로 적는다. */
    public static String change(String before, String after) {
        String from = before == null ? "없음" : before;
        String to = after == null ? "없음" : after;
        return from.equals(to) ? from : from + " → " + to;
    }

    private static void set(String name, String value) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes != null && value != null) {
            attributes.setAttribute(name, value, RequestAttributes.SCOPE_REQUEST);
        }
    }
}
