package com.ldh.backend.cmn.accesshist.util;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** 개인정보 접속이력에 적는 처리 대상자(정보주체)의 표기. 이력의 trgt_info 는 이 모양으로만 쓴다. */
public final class PrvcSubject {

    /** 한 줄에 한 명. 쉼표로 나누면 이름에 쉼표를 넣어 다른 사람인 척할 수 있다. */
    private static final String SEPARATOR = "\n";

    private PrvcSubject() {
    }

    /** '홍길동(hong)'. 없는 아이디로 로그인한 기록처럼 실제 사용자가 아니면 null. */
    public static String label(String userNm, String loginId) {
        if (userNm == null || loginId == null) {
            return null;
        }
        return (userNm + "(" + loginId + ")").replaceAll("\\p{Cntrl}", " ");
    }

    /** 겹치는 사람은 한 번만 적는다. 아무도 없으면 null. */
    public static String join(Collection<String> labels) {
        String joined = labels.stream().filter(Objects::nonNull).distinct()
                .collect(Collectors.joining(SEPARATOR));
        return joined.isEmpty() ? null : joined;
    }

    public static List<String> split(String trgtInfo) {
        return trgtInfo == null ? List.of() : List.of(trgtInfo.split(SEPARATOR));
    }

    /** 쉼표로 이어 maxLength 안에서 보여 준다. 다 못 담으면 몇 명이 빠졌는지 적는다. */
    public static String summary(List<String> labels, int maxLength) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < labels.size(); i++) {
            String next = (i == 0 ? "" : ", ") + labels.get(i);
            if (text.length() + next.length() > maxLength) {
                return text + " 외 " + (labels.size() - i) + "명";
            }
            text.append(next);
        }
        return text.toString();
    }
}
