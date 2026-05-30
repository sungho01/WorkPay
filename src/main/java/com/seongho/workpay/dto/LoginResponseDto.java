package com.seongho.workpay.dto;

import lombok.Getter;

@Getter
public class LoginResponseDto {

    private String accessToken;
    private String name;
    private String message;

    public LoginResponseDto(String accessToken, String name){
        this.accessToken = accessToken;
        this.name = name;
        this.message = name + "님 로그인되었습니다.";
    }
}
