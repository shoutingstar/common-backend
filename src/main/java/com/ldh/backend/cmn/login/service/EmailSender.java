package com.ldh.backend.cmn.login.service;

/**
 * 인증 메일 발송 창구.
 *
 * 지금은 로그에 찍는 구현(LogEmailSender)만 있고, `app.mail.enabled: false` (기본값)일 때 뜬다.
 * 실제 발송으로 바꾸려면 spring-boot-starter-mail 을 추가하고
 * `@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")` 를 단
 * 구현 빈을 하나 만든 뒤, 설정에서 `app.mail.enabled: true` 로 올리면 된다.
 * (라이브러리 추가는 지침 3항에 따라 먼저 확인을 받는다.)
 */
public interface EmailSender {

    /** 인증코드를 보낸다. */
    void sendVerificationCode(String email, String code);
}
