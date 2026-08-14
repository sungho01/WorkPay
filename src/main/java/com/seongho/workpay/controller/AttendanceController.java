package com.seongho.workpay.controller;

import com.seongho.workpay.dto.ApproveAttendanceRequestDto;
import com.seongho.workpay.dto.AttendanceResponseDto;
import com.seongho.workpay.dto.MessageResponseDto;
import com.seongho.workpay.dto.RejectAttendanceRequestDto;
import com.seongho.workpay.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stores/{storeId}/attendances")
public class AttendanceController {
    private final AttendanceService attendanceService;

    @PostMapping("/clock-in")
    public MessageResponseDto clockIn(
            Authentication authentication,
            @PathVariable Long storeId,
            @RequestParam(required = false) Long workScheduleId
    ){
        Long memberId = Long.valueOf(authentication.getName());

        return attendanceService.clockIn(memberId, storeId, workScheduleId);
    }

    @PatchMapping("/{attendanceId}/clock-out")
    public MessageResponseDto clockOut(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long attendanceId
    ){
        Long memberId = Long.valueOf(authentication.getName());

        return attendanceService.clockOut(memberId, storeId, attendanceId);
    }

    @PatchMapping("/{attendanceId}/approve")
    public MessageResponseDto approveAttendance(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long attendanceId,
            @Valid @RequestBody ApproveAttendanceRequestDto requestDto
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return attendanceService.approveAttendance(ownerId, storeId, attendanceId, requestDto);
    }

    @PatchMapping("/{attendanceId}/reject")
    public MessageResponseDto rejectAttendance(
            Authentication authentication,
            @PathVariable Long storeId,
            @PathVariable Long attendanceId,
            @RequestBody  RejectAttendanceRequestDto requestDto
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return attendanceService.rejectAttendance(ownerId, storeId, attendanceId, requestDto);
    }

    @GetMapping
    public List<AttendanceResponseDto> getStoreAttendances(
            Authentication authentication,
            @PathVariable Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return attendanceService.getStoreAttendances(ownerId, storeId, startDate, endDate);
    }

    @GetMapping("/me")
    public List<AttendanceResponseDto> getMyAttendances(
            Authentication authentication,
            @PathVariable Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ){
        Long memberId = Long.valueOf(authentication.getName());

        return attendanceService.getMyAttendances(memberId, storeId, startDate, endDate);
    }
}
