package com.ldh.backend.cmn.interceptor;

import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.exception.ForbiddenException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 이번 요청에서 난 예외를 봐 둔다. 처리하지는 않는다.
 *
 * 이력을 남기는 인터셉터의 afterCompletion 에는 예외가 넘어오지 않는다.
 * GlobalExceptionHandler 가 이미 응답으로 바꿨기 때문이다. 실패사유를 적으려면 여기서 봐 둬야 한다.
 */
@Component
public class HandledException implements HandlerExceptionResolver, Ordered {

    private static final String ATTRIBUTE = HandledException.class.getName();

    /** 다른 예외 처리기보다 먼저 봐야 한다. 앞에서 처리되면 여기까지 오지 않는다. */
    @Override
    public int getOrder() {
        return HIGHEST_PRECEDENCE;
    }

    /** null 을 돌려주면 다음 처리기로 넘어간다. */
    @Override
    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
        request.setAttribute(ATTRIBUTE, ex);
        return null;
    }

    /** afterCompletion 이 받은 예외가 있으면 그것을, 없으면 봐 둔 것을 준다. 둘 다 없으면 null. */
    static Object find(HttpServletRequest request, Exception ex) {
        return ex != null ? ex : request.getAttribute(ATTRIBUTE);
    }

    static boolean isSuccess(Object thrown, HttpServletResponse response) {
        return thrown == null && response.getStatus() < 400;
    }

    /** 우리가 만든 예외의 문구만 적는다. 그 밖의 예외 문구에는 SQL 이나 입력값이 섞일 수 있다. */
    static String failReason(Object thrown, int status) {
        if (thrown instanceof ForbiddenException) {
            return AccessHistCode.FAIL_NO_PERMISSION;
        }
        if (thrown instanceof Exception e
                && e.getClass().getPackage().equals(ForbiddenException.class.getPackage())) {
            return e.getMessage();
        }
        return status >= 400 && status < 500 ? AccessHistCode.FAIL_BAD_REQUEST : AccessHistCode.FAIL_SERVER_ERROR;
    }
}
