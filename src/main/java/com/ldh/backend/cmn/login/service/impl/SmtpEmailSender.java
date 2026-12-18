package com.ldh.backend.cmn.login.service.impl;

import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.login.service.EmailSender;

import jakarta.mail.internet.MimeMessage;

/**
 * SMTP 로 인증 메일을 보내는 구현.
 *
 * `app.mail.enabled: true` 일 때만 뜬다. false(기본)면 {@link LogEmailSender} 가 대신 뜬다.
 * 계정 정보는 소스에 두지 않고 MAIL_USERNAME / MAIL_PASSWORD 환경변수로 받는다.
 * (Gmail 은 2단계 인증을 켠 뒤 "앱 비밀번호"를 발급받아 넣는다.)
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class SmtpEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailSender.class);

    private static final String SUBJECT = "[공통 기반] 이메일 인증코드";

    private final JavaMailSender mailSender;
    private final String from;
    private final String fromName;

    public SmtpEmailSender(JavaMailSender mailSender,
            @Value("${app.mail.from:}") String from,
            @Value("${app.mail.from-name:}") String fromName,
            @Value("${spring.mail.username:}") String mailUsername) {
        this.mailSender = mailSender;
        // app.mail.from 을 안 넣었으면 SMTP 계정을 보내는 사람으로 쓴다.
        // Gmail 은 계정과 다른 주소로 보내면 반송되므로 보통 둘이 같다.
        this.from = StringUtils.hasText(from) ? from : mailUsername;
        this.fromName = fromName;

        if (!StringUtils.hasText(this.from)) {
            throw new IllegalStateException(
                    "app.mail.enabled=true 인데 보내는 사람이 없다. MAIL_FROM 또는 MAIL_USERNAME 을 설정한다.");
        }
    }

    @Override
    public void sendVerificationCode(String email, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setTo(email);
            helper.setSubject(SUBJECT);
            if (StringUtils.hasText(fromName)) {
                helper.setFrom(from, fromName);
            } else {
                helper.setFrom(from);
            }
            helper.setText(buildBody(code), true);

            mailSender.send(message);
            // 인증코드는 로그에 남기지 않는다. 로그만 봐도 남의 계정을 가로챌 수 있기 때문이다.
            log.info("인증 메일을 보냈다. email={}", email);
        } catch (MailException | jakarta.mail.MessagingException
                | java.io.UnsupportedEncodingException e) {
            log.error("인증 메일 발송에 실패했다. email={}", email, e);
            throw new BadRequestException("인증 메일을 보내지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }

    /** 인증코드 본문. 코드만 크게 보이면 되므로 최소한으로 꾸민다. */
    private String buildBody(String code) {
        return """
                <div style="font-family:system-ui,-apple-system,'Malgun Gothic',sans-serif;max-width:480px">
                  <h2 style="margin:0 0 16px">이메일 인증코드</h2>
                  <p style="margin:0 0 16px">아래 6자리 숫자를 입력창에 넣어 주세요.</p>
                  <p style="font-size:28px;font-weight:700;letter-spacing:6px;margin:0 0 16px">%s</p>
                  <p style="margin:0;color:#666;font-size:13px">
                    10분이 지나면 쓸 수 없습니다.<br>
                    본인이 요청한 것이 아니라면 이 메일은 무시하셔도 됩니다.
                  </p>
                </div>
                """.formatted(code);
    }
}
