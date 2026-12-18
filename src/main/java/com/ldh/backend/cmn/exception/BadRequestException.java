package com.ldh.backend.cmn.exception;

/** 요청 값이 업무 규칙에 맞지 않을 때 (400). */
public class BadRequestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BadRequestException(String message) {
        super(message);
    }
}
