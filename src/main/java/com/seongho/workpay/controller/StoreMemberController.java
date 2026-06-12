package com.seongho.workpay.controller;

import com.seongho.workpay.dto.*;
import com.seongho.workpay.service.StoreMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stores")
public class StoreMemberController {
    private final StoreMemberService storeMemberService;

    @PostMapping("/workers/join")
    public StoreMemberResponseDto joinWorker(Authentication authentication, @Valid @RequestBody StoreMemberRequestDto requestDto){
        Long memberId = Long.valueOf(authentication.getName());

        return storeMemberService.joinWorker(memberId, requestDto);
    }

    @GetMapping("/{storeId}/workers/pending")
    public Page<PendingStoreMemberResponseDto> getPendingWorkers(Authentication authentication,@PathVariable Long storeId, Pageable pageable){
        Long memberId = Long.valueOf(authentication.getName());

        return storeMemberService.getPendingWorkers(memberId, storeId, pageable);
    }

    @PatchMapping("/{storeId}/workers/{storeMemberId}/approve")
    public MessageResponseDto approveWorker(Authentication authentication,@PathVariable Long storeMemberId,@PathVariable Long storeId){
        Long memberId = Long.valueOf(authentication.getName());

        return storeMemberService.approveWorker(memberId, storeMemberId, storeId);
    }

    @PatchMapping("/{storeId}/workers/{storeMemberId}/reject")
    public MessageResponseDto rejectWorker(Authentication authentication,@PathVariable Long storeMemberId,@PathVariable Long storeId){
        Long memberId = Long.valueOf(authentication.getName());

        return storeMemberService.rejectWorker(memberId, storeMemberId, storeId);
    }

    @PatchMapping("/{storeId}/workers/{storeMemberId}/deactivate")
    public MessageResponseDto deactivateWorker(Authentication authentication,@PathVariable Long storeMemberId,@PathVariable Long storeId){
        Long memberId = Long.valueOf(authentication.getName());

        return storeMemberService.deactivateWorker(memberId, storeMemberId, storeId);
    }

    @PatchMapping("/{storeId}/workers/{storeMemberId}/hourly-wage")
    public MessageResponseDto changeHourlyWage(Authentication authentication,@PathVariable Long storeMemberId,@PathVariable Long storeId,@Valid @RequestBody ChangeHourlyWageRequestDto requestDto){
        Long memberId = Long.valueOf(authentication.getName());

        return storeMemberService.changeHourlyWage(memberId, storeMemberId, storeId, requestDto);
    }
}
