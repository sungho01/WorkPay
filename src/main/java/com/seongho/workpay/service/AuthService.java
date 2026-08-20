package com.seongho.workpay.service;

import com.seongho.workpay.dto.LoginRequestDto;
import com.seongho.workpay.dto.LoginResponseDto;
import com.seongho.workpay.dto.SignupRequestDto;
import com.seongho.workpay.dto.SignupResponseDto;
import com.seongho.workpay.entity.Member;
import com.seongho.workpay.exception.DuplicateLoginIdException;
import com.seongho.workpay.repository.MemberRepository;
import com.seongho.workpay.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final MemberRepository memberRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SignupResponseDto signup(SignupRequestDto requestDto){
        if(memberRepository.existsByLoginId(requestDto.getLoginId())){
            throw new DuplicateLoginIdException();
        }

        String encodedPassword = passwordEncoder.encode(requestDto.getPassword());

        Member m = new Member(
                requestDto.getLoginId(),
                encodedPassword,
                requestDto.getName(),
                requestDto.getEmail(),
                requestDto.getPhoneNumber(),
                requestDto.getBirthDate()
        );

        memberRepository.save(m);
        return new SignupResponseDto(m.getName());
    }

    @Transactional
    public LoginResponseDto login(LoginRequestDto requestDto) {
        Member member = memberRepository.findByLoginId(requestDto.getLoginId())
                .orElseThrow(() -> new IllegalArgumentException("아이디 또는 비밀번호가 일치하지 않습니다."));

        if (!passwordEncoder.matches(requestDto.getPassword(), member.getPassword())) {
            throw new IllegalArgumentException("아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        String accessToken = jwtProvider.createToken(member.getId(), member.getLoginId());

        return new LoginResponseDto(accessToken, member.getName());
    }
}


