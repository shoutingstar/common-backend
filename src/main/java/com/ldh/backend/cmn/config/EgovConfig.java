package com.ldh.backend.cmn.config;

import org.egovframe.rte.fdl.cmmn.trace.LeaveaTrace;
import org.egovframe.rte.fdl.cmmn.trace.handler.DefaultTraceHandler;
import org.egovframe.rte.fdl.cmmn.trace.handler.TraceHandler;
import org.egovframe.rte.fdl.cmmn.trace.manager.DefaultTraceHandleManager;
import org.egovframe.rte.fdl.cmmn.trace.manager.TraceHandlerService;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;

/**
 * 전자정부 표준프레임워크 공통 설정.
 *
 * EgovAbstractServiceImpl 이 @Resource 로 'messageSource' 와 'leaveaTrace' 빈을 주입받으므로
 * (기존 eGov 프로젝트의 context-common.xml 에 해당) 여기서 자바 설정으로 등록한다.
 */
@Configuration
public class EgovConfig {

    /**
     * 메시지 소스. eGov 실행환경 jar 안의 messages/message-common 과
     * 프로젝트 자체 메시지(src/main/resources/messages/message-ldh)를 함께 읽는다.
     */
    @Bean("messageSource")
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames(
                "classpath:/messages/message-common",
                "classpath:/messages/message-ldh");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setCacheSeconds(60);
        return messageSource;
    }

    @Bean
    public TraceHandler defaultTraceHandler() {
        return new DefaultTraceHandler();
    }

    @Bean
    public PathMatcher antPathMatcher() {
        return new AntPathMatcher();
    }

    @Bean
    public TraceHandlerService traceHandlerService(PathMatcher antPathMatcher, TraceHandler defaultTraceHandler) {
        DefaultTraceHandleManager manager = new DefaultTraceHandleManager();
        manager.setReqExpMatcher(antPathMatcher);
        manager.setPatterns(new String[] { "*" });
        manager.setHandlers(new TraceHandler[] { defaultTraceHandler });
        return manager;
    }

    /** EgovAbstractServiceImpl.leaveaTrace(...) 가 사용하는 빈. 이름이 'leaveaTrace' 여야 한다. */
    @Bean("leaveaTrace")
    public LeaveaTrace leaveaTrace(TraceHandlerService traceHandlerService) {
        LeaveaTrace leaveaTrace = new LeaveaTrace();
        leaveaTrace.setTraceHandlerServices(new TraceHandlerService[] { traceHandlerService });
        return leaveaTrace;
    }
}
