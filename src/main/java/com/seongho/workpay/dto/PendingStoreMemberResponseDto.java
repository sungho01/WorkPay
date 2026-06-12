package com.seongho.workpay.dto;

import com.seongho.workpay.type.StoreMemberStatus;
import lombok.Getter;

@Getter
public class PendingStoreMemberResponseDto {
    Long storeMemberid;
    String memberName;
    String phoneNumber;
    StoreMemberStatus status;

    public PendingStoreMemberResponseDto(Long storeMemberid, String memberName, String phoneNumber, StoreMemberStatus status){
        this.storeMemberid = storeMemberid;
        this.memberName = memberName;
        this.phoneNumber = phoneNumber;
        this.status = status;
    }

}
