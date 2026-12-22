package com.ldh.backend.cmn.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 요청을 보낸 쪽의 IP 를 꺼낸다.
 *
 * 리버스 프록시(nginx 등)를 거치면 getRemoteAddr() 은 프록시의 주소가 된다.
 * 그래서 프록시가 붙여 주는 헤더를 먼저 보고, 없을 때만 소켓 주소를 쓴다.
 * 헤더는 클라이언트가 꾸며낼 수 있으므로 접근 제어에 쓰지 않는다. 기록용이다.
 */
public final class ClientIpUtil {

    /** cmn_access_hist.access_ip 가 VARCHAR(45) 라 IPv6 최대 길이에 맞춘다. */
    public static final int MAX_LENGTH = 45;

    private static final String[] HEADERS = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP"
    };

    private ClientIpUtil() {
    }

    /** 요청에서 접속지 IP 를 꺼낸다. 알아내지 못하면 null 을 준다. */
    public static String resolve(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        for (String header : HEADERS) {
            String value = request.getHeader(header);
            if (isUsable(value)) {
                // X-Forwarded-For 는 "클라이언트, 프록시1, 프록시2" 처럼 쌓인다. 맨 앞이 원래 주소다.
                return trim(value.split(",")[0].trim());
            }
        }
        return trim(request.getRemoteAddr());
    }

    private static boolean isUsable(String value) {
        return value != null && !value.isBlank() && !"unknown".equalsIgnoreCase(value);
    }

    /** 컬럼 길이를 넘기면 자른다. 기록 때문에 로그인이 실패하는 일은 없어야 한다. */
    private static String trim(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.length() <= MAX_LENGTH ? value : value.substring(0, MAX_LENGTH);
    }
}
