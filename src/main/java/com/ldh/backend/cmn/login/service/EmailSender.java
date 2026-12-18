package com.ldh.backend.cmn.login.service;

/**
 * 인증 메일 발송 창구.
 *
 * 구현이 둘 있고 `app.mail.enabled` 로 하나만 뜬다.
 * <ul>
 *   <li>false (기본) → {@code LogEmailSender}. 메일을 보내지 않고 인증코드를 로그에 남긴다.</li>
 *   <li>true → {@code SmtpEmailSender}. SMTP 로 실제 발송한다.</li>
 * </ul>
 *
 * SMTP 계정 정보는 소스에 두지 않고 MAIL_USERNAME / MAIL_PASSWORD 환경변수로 받는다.
 */
public interface EmailSender {

    /** 인증코드를 보낸다. */
    void sendVerificationCode(String email, String code);
}
