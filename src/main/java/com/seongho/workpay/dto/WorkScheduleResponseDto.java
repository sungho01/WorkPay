package com.seongho.workpay.dto;

import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.entity.WorkSchedule;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
public class WorkScheduleResponseDto {

    private Long scheduleId;
    private Long storeMemberId;
    private String workerName;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer breakMinutes;

    public WorkScheduleResponseDto(Long scheduleId, Long storeMemberId, String workerName, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, Integer breakMinutes) {
        this.scheduleId = scheduleId;
        this.storeMemberId = storeMemberId;
        this.workerName = workerName;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.breakMinutes = breakMinutes;
    }

    public static WorkScheduleResponseDto from(WorkSchedule schedule) {
        return new WorkScheduleResponseDto(
                schedule.getId(),
                schedule.getStoreMember().getId(),
                schedule.getStoreMember().getMember().getName(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getBreakMinutes()
        );
    }
}
