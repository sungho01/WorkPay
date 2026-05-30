package com.seongho.workpay.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class PhoneNumberUpdateRequestDto {
    @NotBlank(message = "전화번호를 입력해주세요.")
    private String phoneNumber;

    public PhoneNumberUpdateRequestDto() {};
}
