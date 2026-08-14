package com.seongho.workpay.controller;

import com.seongho.workpay.dto.PayrollResponseDto;
import com.seongho.workpay.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stores/{storeId}/payrolls")
public class PayrollController {
    private final PayrollService payrollService;

    @GetMapping
    public List<PayrollResponseDto> getStorePayrolls(
            Authentication authentication,
            @PathVariable Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ){
        Long ownerId = Long.valueOf(authentication.getName());

        return payrollService.getStorePayrolls(ownerId, storeId, startDate, endDate);
    }

    @GetMapping("/me")
    public PayrollResponseDto getMyPayroll(
            Authentication authentication,
            @PathVariable Long storeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Long memberId = Long.valueOf(authentication.getName());

        return payrollService.getMyPayroll(memberId, storeId, startDate, endDate);
    }
}
