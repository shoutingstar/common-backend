package com.ldh.backend.cmn.exception;

/** 조회 대상이 없을 때 던진다. GlobalExceptionHandler 가 404 로 변환한다. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
