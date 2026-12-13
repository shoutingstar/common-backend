package com.ldh.backend.cmn.exception;

/** 인증 실패·만료 시 던진다. GlobalExceptionHandler 가 401 로 변환한다. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
