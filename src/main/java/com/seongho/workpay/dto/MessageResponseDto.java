package com.seongho.workpay.dto;

import lombok.Getter;

@Getter
public class MessageResponseDto {
    private String message;

    public MessageResponseDto(String message){
        this.message = message;
    }
}
