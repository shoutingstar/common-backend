package com.ldh.backend.cmn.accesshist.util;

import java.util.Collection;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import com.ldh.backend.cmn.accesshist.dto.AccessHistPageResponse;
import com.ldh.backend.cmn.accesshist.dto.PrvcSubjectRow;

/** 컨트롤러가 이번 요청에서 다룬 개인정보를 PrvcAccessInterceptor 에 알려 주는 자리. */
public final class PrvcAccessContext {

    public static final String COUNT_ATTRIBUTE = PrvcAccessContext.class.getName() + ".COUNT";
    public static final String SUBJECTS_ATTRIBUTE = PrvcAccessContext.class.getName() + ".SUBJECTS";

    private PrvcAccessContext() {
    }

    /** 이력 목록 한 쪽을 그대로 돌려주면서, 화면에 실제로 내려간 줄만 알려 준다. 조건에 맞는 전체가 아니다. */
    public static <T extends PrvcSubjectRow> AccessHistPageResponse<T> counted(AccessHistPageResponse<T> response) {
        record(response.content().size(),
                response.content().stream().flatMap(row -> row.prvcSubjects().stream()).toList());
        return response;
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
