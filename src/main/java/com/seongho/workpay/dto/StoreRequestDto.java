package com.seongho.workpay.dto;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;


@Getter
public class StoreRequestDto {

    @NotBlank(message = "가게 이름을 입력해주세요.")
    private String name;

    @NotBlank(message = "주소를 입력해주세요.")
    private String address;

    private String phoneNumber;
    private String businessNumber;

    @NotNull(message =  "월급날을 입력해주세요.")
    @Min(1)
    @Max(31)
    private Integer payDay;

    public StoreRequestDto() {}
}
