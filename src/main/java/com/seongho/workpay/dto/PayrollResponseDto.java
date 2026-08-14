package com.seongho.workpay.dto;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class PayrollResponseDto {
    private Long storeMemberId;
    private String workerName;
    private Integer hourlyWage;
    private Long totalPay;
    private Long totalWorkMinutes;
    private LocalDate startDate;
    private LocalDate endDate;

    public PayrollResponseDto(Long storeMemberId, String workerName, Integer hourlyWage, Long totalPay, Long totalWorkMinutes, LocalDate startDate, LocalDate endDate) {
        this.storeMemberId = storeMemberId;
        this.workerName = workerName;
        this.hourlyWage = hourlyWage;
        this.totalPay = totalPay;
        this.totalWorkMinutes = totalWorkMinutes;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
