package com.seongho.workpay.controller;

import com.seongho.workpay.dto.EmailUpdateRequestDto;
import com.seongho.workpay.dto.MemberResponseDto;
import com.seongho.workpay.dto.PhoneNumberUpdateRequestDto;
import com.seongho.workpay.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/me")
    public MemberResponseDto getMyInfo(Authentication authentication){
        Long memberId = Long.valueOf(authentication.getName());

        return memberService.getMyInfo(memberId);
    }

    @PatchMapping("/me/email")
    public MemberResponseDto changeEmail(Authentication authentication,@Valid @RequestBody EmailUpdateRequestDto requestDto){
        Long memberId = Long.valueOf(authentication.getName());

        return memberService.changeEmail(memberId, requestDto);
    }

    @PatchMapping("/me/phone-number")
    public MemberResponseDto changePhoneNumber(Authentication authentication,@Valid @RequestBody PhoneNumberUpdateRequestDto requestDto){
        Long memberId = Long.valueOf(authentication.getName());

        return memberService.changePhoneNumber(memberId, requestDto);
    }
}
