package com.ldh.backend.cmn.exception;

/** 이미 존재하는 값으로 등록을 시도할 때 던진다. GlobalExceptionHandler 가 409 로 변환한다. */
public class DuplicateException extends RuntimeException {

    public DuplicateException(String message) {
        super(message);
    }
}
