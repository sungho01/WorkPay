package com.seongho.workpay.service;

import com.seongho.workpay.dto.SignupRequestDto;
import com.seongho.workpay.dto.SignupResponseDto;
import com.seongho.workpay.entity.Member;
import com.seongho.workpay.repository.MemberRepository;
import com.seongho.workpay.security.JwtProvider;
import com.seongho.workpay.exception.DuplicateLoginIdException;
import com.seongho.workpay.dto.LoginRequestDto;
import com.seongho.workpay.dto.LoginResponseDto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;

import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private MemberRepository memberRepository;
    @Mock
    private JwtProvider jwtProvider;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void 회원가입_성공() {
        SignupRequestDto requestDto = new SignupRequestDto(
                "testId",
                "1234",
                "테스트",
                "test@test.com",
                "01012345678",
                LocalDate.of(1998, 1, 1)
        );

        when(memberRepository.existsByLoginId("testId")).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("encodedPassword");

        SignupResponseDto response = authService.signup(requestDto);

        assertEquals("테스트", response.getName());

        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(captor.capture());

        Member savedMember = captor.getValue();

        assertEquals("testId", savedMember.getLoginId());
        assertEquals("encodedPassword", savedMember.getPassword());
        assertEquals("테스트", savedMember.getName());
    }

    @Test
    void 회원가입_증복아이디_실패(){
        SignupRequestDto requestDto = new SignupRequestDto(
                "testId",
                "1234",
                "테스트",
                "test@test.com",
                "01012345678",
                LocalDate.of(1998, 1, 1)
        );

        when(memberRepository.existsByLoginId("testId")).thenReturn(true);

        assertThrows(DuplicateLoginIdException.class, () -> authService.signup(requestDto));

        verify(memberRepository, never()).save(any(Member.class));

    }

    @Test
    void 로그인_성공() {
        LoginRequestDto requestDto = new LoginRequestDto("testId", "1234");

        Member member = new Member(
                "testId",
                "encodedPassword",
                "테스트",
                "test@test.com",
                "01012345678",
                LocalDate.of(1998, 1, 1)
        );

        ReflectionTestUtils.setField(member, "id", 1L);

        when(memberRepository.findByLoginId("testId")).thenReturn(Optional.of(member));
        when(passwordEncoder.matches("1234", "encodedPassword")).thenReturn(true);
        when(jwtProvider.createToken(1L, "testId")).thenReturn("accessToken");

        LoginResponseDto response = authService.login(requestDto);

        assertEquals("accessToken", response.getAccessToken());
        assertEquals("테스트", response.getName());
    }

    @Test
    void 로그인_비밀번호불일치_실패() {
        LoginRequestDto requestDto = new LoginRequestDto("testId", "wrongPassword");

        Member member = new Member(
                "testId",
                "encodedPassword",
                "테스트",
                "test@test.com",
                "01012345678",
                LocalDate.of(1998, 1, 1)
        );

        when(memberRepository.findByLoginId("testId")).thenReturn(Optional.of(member));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.login(requestDto));

        verify(jwtProvider, never()).createToken(anyLong(), anyString());
    }
}
