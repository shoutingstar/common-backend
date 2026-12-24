package com.ldh.backend.cmn.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ldh.backend.cmn.util.ClientIpUtil;
import com.ldh.backend.cmn.workhist.annotation.WorkHist;
import com.ldh.backend.cmn.workhist.dto.WorkHistRecord;
import com.ldh.backend.cmn.workhist.service.EgovWorkHistService;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * {@link WorkHist} 가 붙은 API 가 끝나면 업무 이력을 남긴다.
 * PrvcAccessInterceptor 와 같은 이유로 AdminInterceptor 보다 앞에 돈다.
 */
@Component
public class WorkHistInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WorkHistInterceptor.class);

    private final EgovWorkHistService workHistService;

    public WorkHistInterceptor(EgovWorkHistService workHistService) {
        this.workHistService = workHistService;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod method)) {
            return;
        }
        WorkHist work = method.getMethodAnnotation(WorkHist.class);
        if (work == null || !(request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) instanceof Long userId)) {
            return;
        }

        Object thrown = HandledException.find(request, ex);
        boolean success = HandledException.isSuccess(thrown, response);
        Object detail = request.getAttribute(WorkHistContext.DETAIL_ATTRIBUTE);

        try {
            workHistService.insertWork(userId, new WorkHistRecord(
                    work.pageUrl(), work.info(), work.type(),
                    detail == null ? work.work() : work.work() + ": " + detail,
                    (String) request.getAttribute(WorkHistContext.TARGET_ATTRIBUTE),
                    ClientIpUtil.resolve(request), success,
                    success ? null : HandledException.failReason(thrown, response.getStatus())));
        } catch (RuntimeException e) {
            // 응답은 이미 나갔다. 되돌릴 수 없으니 기록이 빠졌다는 사실이라도 로그에 남긴다.
            log.error("업무 이력을 남기지 못했습니다: userId={}, pageUrl={}, work={}",
                    userId, work.pageUrl(), work.work(), e);
        }
    }
}
