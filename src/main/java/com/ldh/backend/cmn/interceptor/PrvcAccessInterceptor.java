package com.ldh.backend.cmn.interceptor;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;

import com.ldh.backend.cmn.accesshist.annotation.PrvcAccess;
import com.ldh.backend.cmn.accesshist.service.EgovPrvcAccessHistService;
import com.ldh.backend.cmn.accesshist.util.AccessHistCode;
import com.ldh.backend.cmn.accesshist.util.PrvcAccessContext;
import com.ldh.backend.cmn.accesshist.vo.PrvcAccessHistVO;
import com.ldh.backend.cmn.exception.ForbiddenException;
import com.ldh.backend.cmn.util.ClientIpUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * {@link PrvcAccess} 가 붙은 API 가 끝나면 개인정보 접속이력을 남긴다.
 *
 * AuthInterceptor 와 AdminInterceptor 사이에 돈다. 관리자 확인보다 앞에 있어야
 * 권한이 없어 막힌 시도까지 남는다. (자기 preHandle 이 돈 인터셉터만 afterCompletion 이 불린다)
 *
 * afterCompletion 에는 예외가 넘어오지 않는다. GlobalExceptionHandler 가 이미 응답으로 바꿨기 때문이다.
 * 실패사유를 적으려고 HandlerExceptionResolver 도 겸해서, 처리는 하지 않고 예외만 봐 둔다.
 */
@Component
public class PrvcAccessInterceptor implements HandlerInterceptor, HandlerExceptionResolver, Ordered {

    private static final Logger log = LoggerFactory.getLogger(PrvcAccessInterceptor.class);

    private static final String EXCEPTION_ATTRIBUTE = PrvcAccessInterceptor.class.getName() + ".EXCEPTION";

    private final EgovPrvcAccessHistService prvcAccessHistService;

    public PrvcAccessInterceptor(EgovPrvcAccessHistService prvcAccessHistService) {
        this.prvcAccessHistService = prvcAccessHistService;
    }

    /** 다른 예외 처리기보다 먼저 봐야 한다. 앞에서 처리되면 여기까지 오지 않는다. */
    @Override
    public int getOrder() {
        return HIGHEST_PRECEDENCE;
    }

    /** null 을 돌려주면 다음 처리기로 넘어간다. */
    @Override
    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
        request.setAttribute(EXCEPTION_ATTRIBUTE, ex);
        return null;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod method)) {
            return;
        }
        PrvcAccess access = method.getMethodAnnotation(PrvcAccess.class);
        if (access == null || !(request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) instanceof Long userId)) {
            return;
        }

        Object thrown = ex != null ? ex : request.getAttribute(EXCEPTION_ATTRIBUTE);
        boolean success = thrown == null && response.getStatus() < 400;

        PrvcAccessHistVO hist = new PrvcAccessHistVO();
        hist.setAccessIp(ClientIpUtil.resolve(request));
        hist.setPrcsTypeCd(access.type());
        // 권한이 없어 막힌 것만 접속 실패다. 들어간 뒤에 잘못된 것은 접속 성공, 처리 실패다.
        hist.setAccessRsltCd(thrown instanceof ForbiddenException
                ? AccessHistCode.RSLT_FAIL : AccessHistCode.RSLT_SUCCESS);
        hist.setPrcsRsltCd(success ? AccessHistCode.RSLT_SUCCESS : AccessHistCode.RSLT_FAIL);
        hist.setPrcsCnt(success ? count(request) : 0);
        hist.setTrgtInfo(success ? (String) request.getAttribute(PrvcAccessContext.SUBJECTS_ATTRIBUTE) : null);
        hist.setFailRsn(success ? null : failReason(thrown, response.getStatus()));

        try {
            prvcAccessHistService.insertPrvcAccess(userId, access.pageUrl(), targetUserId(request), hist);
        } catch (RuntimeException e) {
            // 응답은 이미 나갔다. 되돌릴 수 없으니 기록이 빠졌다는 사실이라도 로그에 남긴다.
            log.error("개인정보 접속이력을 남기지 못했습니다: userId={}, pageUrl={}, type={}",
                    userId, access.pageUrl(), access.type(), e);
        }
    }

    private static int count(HttpServletRequest request) {
        return request.getAttribute(PrvcAccessContext.COUNT_ATTRIBUTE) instanceof Integer count ? count : 1;
    }

    /**
     * 경로의 {userId}. 실패했거나 권한이 없어 막힌 요청도 누구를 건드리려 했는지는 남긴다.
     * 목록처럼 경로에 없거나 숫자가 아니면 null.
     */
    private static Long targetUserId(HttpServletRequest request) {
        if (request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE) instanceof Map<?, ?> variables
                && variables.get("userId") instanceof String value) {
            try {
                return Long.valueOf(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /** 우리가 만든 예외의 문구만 적는다. 그 밖의 예외 문구에는 SQL 이나 입력값이 섞일 수 있다. */
    private static String failReason(Object thrown, int status) {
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
