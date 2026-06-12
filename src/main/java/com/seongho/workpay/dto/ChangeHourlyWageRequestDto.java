package com.seongho.workpay.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ChangeHourlyWageRequestDto {

    @NotNull(message = "최저시급을 입력해주세요.")
    private Integer hourlyWage;

    public ChangeHourlyWageRequestDto() {};
}
