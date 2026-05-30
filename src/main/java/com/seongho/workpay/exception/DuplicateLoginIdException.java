package com.seongho.workpay.exception;

public class DuplicateLoginIdException extends RuntimeException {
    public DuplicateLoginIdException() {
        super("중복된 아이디입니다.");
    }
}
