package com.seongho.workpay.dto;

import com.seongho.workpay.type.StoreMemberStatus;
import lombok.Getter;

@Getter
public class PendingStoreMemberResponseDto {
    private Long storeMemberid;
    private String memberName;
    private String phoneNumber;
    private StoreMemberStatus status;

    public PendingStoreMemberResponseDto(Long storeMemberid, String memberName, String phoneNumber, StoreMemberStatus status){
        this.storeMemberid = storeMemberid;
        this.memberName = memberName;
        this.phoneNumber = phoneNumber;
        this.status = status;
    }

}
