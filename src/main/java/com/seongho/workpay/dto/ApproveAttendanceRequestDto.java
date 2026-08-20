package com.seongho.workpay.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalTime;

@Getter
public class ApproveAttendanceRequestDto {

    @NotNull(message = "승인할 시간을 입력해주세요.")
    private LocalTime approvedStartTime;
    @NotNull(message = "승인할 시간을 입력해주세요.")
    private LocalTime approvedEndTime;

    private Integer approvedBreakMinutes;
    private String approvalComment;


    public ApproveAttendanceRequestDto() {}
}
