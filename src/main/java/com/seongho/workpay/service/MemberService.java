package com.seongho.workpay.service;

import com.seongho.workpay.dto.EmailUpdateRequestDto;
import com.seongho.workpay.dto.MemberResponseDto;
import com.seongho.workpay.dto.PhoneNumberUpdateRequestDto;
import com.seongho.workpay.entity.Member;
import com.seongho.workpay.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService{
    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public MemberResponseDto getMyInfo(Long memberId){
        Member m = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        return new MemberResponseDto(m.getLoginId(), m.getName(), m.getEmail(), m.getPhoneNumber(), m.getBirthDate(), m.getCreatedAt());
    }

    @Transactional
    public MemberResponseDto changeEmail(Long memberId, EmailUpdateRequestDto requestDto){
        Member m = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));
        m.changeEmail(requestDto.getEmail());

        return new MemberResponseDto(m.getLoginId(), m.getName(), m.getEmail(), m.getPhoneNumber(), m.getBirthDate(), m.getCreatedAt());
    }

    @Transactional
    public MemberResponseDto changePhoneNumber(Long memberId, PhoneNumberUpdateRequestDto requestDto){
        Member m = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));
        m.changePhoneNumber(requestDto.getPhoneNumber());

        return new MemberResponseDto(m.getLoginId(), m.getName(), m.getEmail(), m.getPhoneNumber(), m.getBirthDate(), m.getCreatedAt());
    }
}
