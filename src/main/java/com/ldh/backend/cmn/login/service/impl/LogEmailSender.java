package com.ldh.backend.cmn.login.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.ldh.backend.cmn.login.service.EmailSender;

/**
 * 개발용 발송 구현. 메일을 보내지 않고 인증코드를 로그에 남긴다.
 * `app.mail.enabled: true` 로 올리면 이 빈은 뜨지 않으므로, 그때는 실제 발송 구현이 있어야 한다.
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
public class LogEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(LogEmailSender.class);

    @Override
    public void sendVerificationCode(String email, String code) {
        log.warn("[개발용] 메일을 보내지 않고 인증코드를 로그에만 남긴다. email={}, code={}", email, code);
    }
}
