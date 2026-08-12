package com.seongho.workpay.controller;

import com.seongho.workpay.dto.MessageResponseDto;
import com.seongho.workpay.dto.WorkScheduleRequestDto;
import com.seongho.workpay.dto.WorkScheduleResponseDto;
import com.seongho.workpay.dto.WorkScheduleUpdateRequestDto;
import com.seongho.workpay.service.WorkScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stores/{storeId}")
public class WorkScheduleController {

    private final WorkScheduleService workScheduleService;

    @PostMapping("/workers/{storeMemberId}/schedules")
    public MessageResponseDto createSchedules(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long storeMemberId,
            @Valid @RequestBody WorkScheduleRequestDto requestDto
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return workScheduleService.createSchedules(ownerId, storeId, storeMemberId, requestDto);
    }

    @PutMapping("/schedules/{workScheduleId}")
    public MessageResponseDto updateSchedule(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long workScheduleId,
            @Valid @RequestBody WorkScheduleUpdateRequestDto requestDto
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return workScheduleService.updateSchedule(ownerId, storeId, workScheduleId, requestDto);
    }

    @DeleteMapping("/schedules")
    public MessageResponseDto deleteSchedules(
            Authentication authentication,
            @PathVariable Long storeId,
            @RequestBody List<Long> workScheduleIds
    ) {
        Long ownerId = Long.valueOf(authentication.getName());

        return workScheduleService.deleteSchedules(ownerId, storeId, workScheduleIds);
    }

    @GetMapping("/schedules")
    public List<WorkScheduleResponseDto> getStoreSchedules(
            Authentication authentication,
            @PathVariable Long storeId
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return workScheduleService.getStoreSchedules(ownerId, storeId);
    }

    @GetMapping("/workers/{storeMemberId}/schedules")
    public List<WorkScheduleResponseDto> getWorkerSchedules(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long storeMemberId
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return workScheduleService.getWorkerSchedules(ownerId, storeId, storeMemberId);
    }

    @GetMapping("/schedules/me")
    public List<WorkScheduleResponseDto> getMySchedules(
            Authentication authentication,
            @PathVariable Long storeId
    ){
        Long memberId = Long.valueOf(authentication.getName());

        return  workScheduleService.getMySchedules(memberId, storeId);
    }

    @GetMapping("/schedules/{scheduleId}")
    public WorkScheduleResponseDto getScheduleDetail(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long scheduleId
    ){
        Long memberId = Long.valueOf(authentication.getName());

        return workScheduleService.getScheduleDetail(memberId, storeId, scheduleId);
    }
}
