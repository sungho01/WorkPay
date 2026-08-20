package com.seongho.workpay.dto;

import lombok.Getter;

@Getter
public class StoreResponseDto {

    private Long storeId;

    private String name;
    private String inviteCode;
    private String message;


    public StoreResponseDto(Long storeId, String name, String inviteCode){
        this.storeId = storeId;
        this.name = name;
        this.inviteCode = inviteCode;
        this.message = name + " 매장이 생성되었습니다.";
    }

}
