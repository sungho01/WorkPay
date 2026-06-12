package com.seongho.workpay.controller;

import com.seongho.workpay.dto.StoreRequestDto;
import com.seongho.workpay.dto.StoreResponseDto;
import com.seongho.workpay.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stores")
public class StoreController {
    private final StoreService storeService;

    @PostMapping("/create")
    public StoreResponseDto createStore(Authentication authentication, @Valid @RequestBody StoreRequestDto requestDto){
        Long memberId = Long.valueOf(authentication.getName());

        return storeService.createStore(memberId, requestDto);
    }
}
