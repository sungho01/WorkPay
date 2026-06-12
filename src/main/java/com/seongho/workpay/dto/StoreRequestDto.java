package com.seongho.workpay.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class StoreRequestDto {

    @NotBlank(message = "가게 이름을 입력해주세요.")
    private String name;

    @NotBlank(message = "주소를 입력해주세요.")
    private String address;

    private String phoneNumber;
    private String businessNumber;

    private Integer toleranceMinutes;

    public StoreRequestDto() {};
}
