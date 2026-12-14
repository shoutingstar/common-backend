package com.ldh.backend.cmn.exception;

/** 로그인은 했으나 해당 기능을 쓸 권한이 없을 때 (HTTP 403). */
public class ForbiddenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(message);
    }
}
