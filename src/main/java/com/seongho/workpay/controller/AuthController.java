package com.seongho.workpay.controller;

import com.seongho.workpay.dto.LoginRequestDto;
import com.seongho.workpay.dto.LoginResponseDto;
import com.seongho.workpay.dto.SignupRequestDto;
import com.seongho.workpay.dto.SignupResponseDto;
import com.seongho.workpay.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public SignupResponseDto signup(@Valid @RequestBody SignupRequestDto requestDto){
        return authService.signup(requestDto);
    }

    @PostMapping("/login")
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto requestDto){
        return authService.login(requestDto);
    }
}
