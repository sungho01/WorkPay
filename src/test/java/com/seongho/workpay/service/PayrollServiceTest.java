package com.seongho.workpay.service;

import com.seongho.workpay.repository.AttendanceRepository;
import com.seongho.workpay.repository.StoreMemberRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.seongho.workpay.dto.PayrollResponseDto;
import com.seongho.workpay.entity.Attendance;
import com.seongho.workpay.entity.Member;
import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.type.AttendanceStatus;
import com.seongho.workpay.type.StoreMemberRole;
import com.seongho.workpay.type.StoreMemberStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PayrollServiceTest {
    @Mock
    private StoreMemberRepository storeMemberRepository;
    @Mock
    private AttendanceRepository attendanceRepository;

    @InjectMocks
    private PayrollService payrollService;

    @Test
    void 사장_급여조회_휴게시간차감_성공() {
        Long ownerId = 1L;
        Long storeId = 1L;
        Long workerStoreMemberId = 10L;

        LocalDate startDate = LocalDate.of(2026, 8, 1);
        LocalDate endDate = LocalDate.of(2026, 8, 31);
        LocalDate workDate = LocalDate.of(2026, 8, 20);

        StoreMember owner = mock(StoreMember.class);
        StoreMember worker = mock(StoreMember.class);
        Member workerMember = mock(Member.class);
        Attendance attendance = mock(Attendance.class);

        when(owner.getRole()).thenReturn(StoreMemberRole.OWNER);

        when(worker.getId()).thenReturn(workerStoreMemberId);
        when(worker.getHourlyWage()).thenReturn(10000);
        when(worker.getMember()).thenReturn(workerMember);
        when(workerMember.getName()).thenReturn("알바생");

        when(attendance.getStoreMember()).thenReturn(worker);
        when(attendance.getWorkDate()).thenReturn(workDate);
        when(attendance.getApprovedStartTime()).thenReturn(LocalTime.of(18, 0));
        when(attendance.getApprovedEndTime()).thenReturn(LocalTime.of(22, 0));
        when(attendance.getApprovedBreakMinutes()).thenReturn(30);

        when(storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId))
                .thenReturn(Optional.of(owner));

        when(attendanceRepository.findByStoreMember_Store_IdAndStatusAndWorkDateBetweenOrderByWorkDateAsc(
                storeId,
                AttendanceStatus.APPROVED,
                startDate,
                endDate
        )).thenReturn(List.of(attendance));

        when(storeMemberRepository.findByStore_IdAndRoleAndStatus(
                storeId,
                StoreMemberRole.WORKER,
                StoreMemberStatus.ACTIVE
        )).thenReturn(List.of(worker));

        when(storeMemberRepository.findByIdAndStore_Id(workerStoreMemberId, storeId))
                .thenReturn(Optional.of(worker));

        List<PayrollResponseDto> result = payrollService.getStorePayrolls(ownerId, storeId, startDate, endDate);

        assertEquals(1, result.size());
        assertEquals(workerStoreMemberId, result.get(0).getStoreMemberId());
        assertEquals("알바생", result.get(0).getWorkerName());
        assertEquals(10000, result.get(0).getHourlyWage());
        assertEquals(210L, result.get(0).getTotalWorkMinutes());
        assertEquals(35000L, result.get(0).getTotalPay());
    }

    @Test
    void 알바생_본인급여조회_휴게시간차감_성공() {
        Long memberId = 2L;
        Long storeId = 1L;
        Long storeMemberId = 10L;

        LocalDate startDate = LocalDate.of(2026, 8, 1);
        LocalDate endDate = LocalDate.of(2026, 8, 31);
        LocalDate workDate = LocalDate.of(2026, 8, 20);

        StoreMember worker = mock(StoreMember.class);
        Member member = mock(Member.class);
        Attendance attendance = mock(Attendance.class);

        when(worker.getId()).thenReturn(storeMemberId);
        when(worker.getRole()).thenReturn(StoreMemberRole.WORKER);
        when(worker.getStatus()).thenReturn(StoreMemberStatus.ACTIVE);
        when(worker.getHourlyWage()).thenReturn(10000);
        when(worker.getMember()).thenReturn(member);

        when(member.getName()).thenReturn("알바생");

        when(attendance.getWorkDate()).thenReturn(workDate);
        when(attendance.getApprovedStartTime()).thenReturn(LocalTime.of(18, 0));
        when(attendance.getApprovedEndTime()).thenReturn(LocalTime.of(22, 0));
        when(attendance.getApprovedBreakMinutes()).thenReturn(30);

        when(storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId))
                .thenReturn(Optional.of(worker));

        when(attendanceRepository.findByStoreMember_IdAndStatusAndWorkDateBetweenOrderByWorkDateAsc(
                storeMemberId,
                AttendanceStatus.APPROVED,
                startDate,
                endDate
        )).thenReturn(List.of(attendance));

        PayrollResponseDto result = payrollService.getMyPayroll(memberId, storeId, startDate, endDate);

        assertEquals(storeMemberId, result.getStoreMemberId());
        assertEquals("알바생", result.getWorkerName());
        assertEquals(10000, result.getHourlyWage());
        assertEquals(210L, result.getTotalWorkMinutes());
        assertEquals(35000L, result.getTotalPay());
    }
}
