package com.seongho.workpay.dto;

import lombok.Getter;

@Getter
public class SignupResponseDto {
    private String name;
    private String message;

    public SignupResponseDto(String name) {
        this.name = name;
        this.message = name + "님 회원가입이 완료되었습니다.";
    }
}
