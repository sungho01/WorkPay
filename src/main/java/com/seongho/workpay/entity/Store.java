package com.seongho.workpay.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String inviteCode;


    private String address;
    private String phoneNumber;
    private String businessNumber;

    @Column(nullable = false)
    private Integer payDay;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Store(String name, String inviteCode, String address, String phoneNumber, String businessNumber, Integer payDay) {
        this.name = name;
        this.inviteCode = inviteCode;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.businessNumber = businessNumber;
        this.createdAt = LocalDateTime.now();
        this.payDay = payDay;
    }
}
