package com.seongho.workpay.dto;

import com.seongho.workpay.type.StoreMemberStatus;
import lombok.Getter;

@Getter
public class StoreMemberResponseDto {
    private String storeName;
    private StoreMemberStatus status;
    private String message;

    public StoreMemberResponseDto(String storeName, StoreMemberStatus status) {
        this.storeName = storeName;
        this.status = status;
        this.message = storeName + "에 직원 신청이 완료되었습니다.";
    }
}
