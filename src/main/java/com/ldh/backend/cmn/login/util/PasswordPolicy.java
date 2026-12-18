package com.ldh.backend.cmn.login.util;

import com.ldh.backend.cmn.exception.BadRequestException;

/**
 * 비밀번호 규칙. KISA '패스워드 선택 및 이용 안내서' 기준을 따른다.
 *
 * 영문·숫자·특수문자 세 가지를 문자 종류로 세고,
 *   - 3종을 모두 섞으면 8자 이상
 *   - 2종만 섞으면 10자 이상
 * 이어야 한다. 길이는 최대 20자다.
 */
public final class PasswordPolicy {

    /** 3종 조합일 때 최소 길이. */
    private static final int MIN_LENGTH_3_KINDS = 8;
    /** 2종 조합일 때 최소 길이. */
    private static final int MIN_LENGTH_2_KINDS = 10;
    /** 최대 길이. BCrypt 가 72바이트까지만 보므로 넉넉히 아래로 잡는다. */
    private static final int MAX_LENGTH = 20;

    /** 화면에 그대로 띄울 수 있는 안내 문구. */
    public static final String DESCRIPTION =
            "영문·숫자·특수문자 3종을 모두 쓰면 8자 이상, 2종만 쓰면 10자 이상이어야 합니다. (최대 20자)";

    private PasswordPolicy() {
    }

    /** 규칙에 어긋나면 BadRequestException 을 던진다. */
    public static void validate(String password) {
        if (password == null || password.isBlank()) {
            throw new BadRequestException("비밀번호는 필수입니다.");
        }
        if (password.length() > MAX_LENGTH) {
            throw new BadRequestException("비밀번호는 " + MAX_LENGTH + "자를 넘을 수 없습니다.");
        }
        if (password.contains(" ")) {
            throw new BadRequestException("비밀번호에 공백은 쓸 수 없습니다.");
        }

        int kinds = countKinds(password);
        if (kinds < 2) {
            throw new BadRequestException("비밀번호는 " + DESCRIPTION);
        }
        int required = (kinds >= 3) ? MIN_LENGTH_3_KINDS : MIN_LENGTH_2_KINDS;
        if (password.length() < required) {
            throw new BadRequestException("비밀번호는 " + DESCRIPTION);
        }
    }

    /** 섞여 있는 문자 종류 수 (영문/숫자/특수문자). */
    private static int countKinds(String password) {
        boolean letter = false;
        boolean digit = false;
        boolean special = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                letter = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            } else {
                special = true;
            }
        }
        return (letter ? 1 : 0) + (digit ? 1 : 0) + (special ? 1 : 0);
    }
}
