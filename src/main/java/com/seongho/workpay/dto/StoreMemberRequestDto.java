package com.seongho.workpay.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class StoreMemberRequestDto {
    @NotBlank(message = "초대코드를 입력해주세요.")
    private String inviteCode;

    private Integer hourlyWage;

    public StoreMemberRequestDto() {};

}
