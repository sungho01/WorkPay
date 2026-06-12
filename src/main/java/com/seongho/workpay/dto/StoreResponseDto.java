package com.seongho.workpay.dto;

import lombok.Getter;

@Getter
public class StoreResponseDto {

    private String name;
    private String inviteCode;
    private String message;


    public StoreResponseDto(String name, String inviteCode){
        this.name = name;
        this.inviteCode = inviteCode;
        this.message = name + " 매장이 생성되었습니다.";
    }

}
