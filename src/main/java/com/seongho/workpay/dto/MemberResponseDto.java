package com.seongho.workpay.dto;

import jakarta.persistence.Column;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class MemberResponseDto {

    private String loginId;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDate birthDate;
    private LocalDateTime createdAt;

    public MemberResponseDto(String loginId, String name, String email, String phoneNumber, LocalDate birthDate, LocalDateTime createdAt){
        this.loginId = loginId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.createdAt = createdAt;
    }

}
