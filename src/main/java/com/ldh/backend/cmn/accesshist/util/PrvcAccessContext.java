package com.ldh.backend.cmn.accesshist.util;

import java.util.Collection;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/** 컨트롤러가 이번 요청에서 다룬 개인정보를 PrvcAccessInterceptor 에 알려 주는 자리. */
public final class PrvcAccessContext {

    public static final String COUNT_ATTRIBUTE = PrvcAccessContext.class.getName() + ".COUNT";
    public static final String SUBJECTS_ATTRIBUTE = PrvcAccessContext.class.getName() + ".SUBJECTS";

    private PrvcAccessContext() {
    }

    /**
     * @param count    개인정보가 담긴 줄 수
     * @param subjects 누구의 정보였는지. PrvcSubject.label 로 만든 값
     */
    public static void record(int count, Collection<String> subjects) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            attributes.setAttribute(COUNT_ATTRIBUTE, count, RequestAttributes.SCOPE_REQUEST);
            String joined = PrvcSubject.join(subjects);
            if (joined != null) {
                attributes.setAttribute(SUBJECTS_ATTRIBUTE, joined, RequestAttributes.SCOPE_REQUEST);
            }
        }
    }
}
