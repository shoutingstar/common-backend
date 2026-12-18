package com.ldh.backend.cmn.login.util;

/**
 * 이메일 인증을 왜 하는지 구분하는 값. cmn_email_auth.purpose 에 그대로 담긴다.
 *
 * 목적을 나눠 두는 이유는, 가입하려고 받은 코드로 남의 비밀번호를 재설정하는 식의
 * 다른 용도 재사용을 막기 위해서다. 코드를 확인할 때 목적까지 같아야 통과시킨다.
 */
public final class EmailAuthPurpose {

    /** 회원가입. 아직 가입하지 않은 이메일이어야 한다. */
    public static final String SIGNUP = "SIGNUP";
    /** 아이디 찾기. 이미 가입한 이메일이어야 한다. */
    public static final String FIND_ID = "FIND_ID";
    /** 비밀번호 재설정. 이미 가입한 이메일이어야 한다. */
    public static final String RESET_PW = "RESET_PW";

    private EmailAuthPurpose() {
    }

    /** 가입한 계정이 있어야 하는 목적인지. */
    public static boolean requiresExistingUser(String purpose) {
        return FIND_ID.equals(purpose) || RESET_PW.equals(purpose);
    }
}
