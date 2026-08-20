package com.seongho.workpay.service;

import com.seongho.workpay.dto.ApproveAttendanceRequestDto;
import com.seongho.workpay.dto.AttendanceResponseDto;
import com.seongho.workpay.dto.MessageResponseDto;
import com.seongho.workpay.dto.RejectAttendanceRequestDto;
import com.seongho.workpay.entity.Attendance;
import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.entity.WorkSchedule;
import com.seongho.workpay.repository.AttendanceRepository;
import com.seongho.workpay.repository.StoreMemberRepository;
import com.seongho.workpay.repository.WorkScheduleRepository;
import com.seongho.workpay.type.AttendanceJudgment;
import com.seongho.workpay.type.AttendanceStatus;
import com.seongho.workpay.type.StoreMemberRole;
import com.seongho.workpay.type.StoreMemberStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final StoreMemberRepository storeMemberRepository;
    private final WorkScheduleRepository workScheduleRepository;
    private final AttendanceRepository attendanceRepository;

    @Transactional
    public MessageResponseDto clockIn(Long memberId, Long storeId, Long workScheduleId){
        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 직원만 출근할 수 있습니다."));

        if(m.getRole() != StoreMemberRole.WORKER || m.getStatus() != StoreMemberStatus.ACTIVE){
            throw new IllegalArgumentException("해당 매장 직원만 출근할 수 있습니다.");
        }

        if(attendanceRepository.existsByStatusAndStoreMember_Id(AttendanceStatus.CLOCKED_IN, m.getId())){
            throw new IllegalArgumentException("이미 출근 처리된 기록이 있습니다.");
        }

        WorkSchedule w = null;
        if(workScheduleId != null){
            w  = workScheduleRepository.findByIdAndStoreMember_Id(workScheduleId, m.getId()).orElseThrow(()->new IllegalArgumentException("해당 직원의 근무 일정이 아닙니다."));
        }
        LocalDate workDate = LocalDate.now();
        LocalDateTime actualClockInTime = LocalDateTime.now();

        Attendance attendance = Attendance.createClockIn(m, w, workDate, actualClockInTime);
        attendanceRepository.save(attendance);

        return new MessageResponseDto("출근 처리되었습니다.");
    }

    @Transactional
    public MessageResponseDto clockOut(Long memberId, Long storeId, Long attendanceId){
        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 직원만 퇴근할 수 있습니다."));

        if(m.getRole() != StoreMemberRole.WORKER || m.getStatus() != StoreMemberStatus.ACTIVE){
            throw new IllegalArgumentException("해당 매장 직원만 퇴근할 수 있습니다.");
        }

        Attendance attendance = attendanceRepository
                .findByIdAndStoreMember_Id(attendanceId, m.getId())
                .orElseThrow(() -> new IllegalArgumentException("퇴근 처리할 출근 기록이 없습니다."));

        AttendanceJudgment judgment;
        LocalDateTime actualClockOutTime = LocalDateTime.now();

        if(attendance.getWorkSchedule() != null){
            WorkSchedule schedule = attendance.getWorkSchedule();

            LocalDate workDate = attendance.getWorkDate();

            LocalDateTime scheduleStart =
                    LocalDateTime.of(workDate, schedule.getStartTime());

            LocalDateTime scheduleEnd =
                    LocalDateTime.of(workDate, schedule.getEndTime());

            if (schedule.getEndTime().isBefore(schedule.getStartTime())) {
                scheduleEnd = scheduleEnd.plusDays(1);
            }

            long diffClockIn = Duration.between(scheduleStart, attendance.getActualClockInTime()).toMinutes();
            long diffClockOut = Duration.between(scheduleEnd, actualClockOutTime).toMinutes();

            if(-15 <= diffClockIn && diffClockIn  <= 15
               && -15 <= diffClockOut && diffClockOut  <= 15){
                judgment = AttendanceJudgment.NORMAL;
            }
            else{
                judgment = AttendanceJudgment.NEED_REVIEW;
            }

        }
        else{
            judgment = AttendanceJudgment.UNSCHEDULED;
        }

        attendance.clockOut(actualClockOutTime, judgment);

        return new MessageResponseDto("퇴근 처리되었습니다.");
    }

    @Transactional
    public MessageResponseDto approveAttendance(Long memberId, Long storeId, Long attendanceId, ApproveAttendanceRequestDto requestDto){

        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 사장만 승인할 수 있습니다."));
        if(m.getRole() != StoreMemberRole.OWNER){
            throw new IllegalArgumentException("해당 매장 사장만 승인할 수 있습니다.");
        }

        Attendance attendance = attendanceRepository.findByIdAndStoreMember_Store_Id(attendanceId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장의 출퇴근 기록이 아닙니다."));

        attendance.approve(requestDto.getApprovedStartTime(), requestDto.getApprovedEndTime(), requestDto.getApprovedBreakMinutes(), requestDto.getApprovalComment());

        return new MessageResponseDto("승인 완료되었습니다.");
    }

    @Transactional
    public MessageResponseDto rejectAttendance(Long memberId, Long storeId, Long attendanceId, RejectAttendanceRequestDto requestDto){

        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 사장만 반려할 수 있습니다."));
        if(m.getRole() != StoreMemberRole.OWNER){
            throw new IllegalArgumentException("해당 매장 사장만 반려할 수 있습니다.");
        }

        Attendance attendance = attendanceRepository.findByIdAndStoreMember_Store_Id(attendanceId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장의 출퇴근 기록이 아닙니다."));

        attendance.reject(requestDto.getReason());

        return new MessageResponseDto("반려 완료되었습니다.");
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponseDto> getStoreAttendances(Long memberId, Long storeId, LocalDate startDate, LocalDate endDate){
        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 사장만 조회할 수 있습니다."));
        if(m.getRole() != StoreMemberRole.OWNER){
            throw new IllegalArgumentException("해당 매장 사장만 조회할 수 있습니다.");
        }

        List<Attendance> attendances = attendanceRepository.findByStoreMember_Store_IdAndWorkDateBetweenOrderByWorkDateAsc(storeId, startDate, endDate);

        List<AttendanceResponseDto> result = new ArrayList<>();

        for(Attendance attendance : attendances){
            result.add(new AttendanceResponseDto(attendance));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponseDto> getMyAttendances(Long memberId, Long storeId, LocalDate startDate, LocalDate endDate){
        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 직원만 조회할 수 있습니다."));
        if(m.getRole() != StoreMemberRole.WORKER || m.getStatus() != StoreMemberStatus.ACTIVE){
            throw new IllegalArgumentException("해당 매장 직원만 조회할 수 있습니다.");
        }

        List<Attendance> attendances = attendanceRepository.findByStoreMember_IdAndWorkDateBetweenOrderByWorkDateAsc(m.getId(), startDate, endDate);

        List<AttendanceResponseDto> result = new ArrayList<>();

        for(Attendance attendance : attendances){
            result.add(new AttendanceResponseDto(attendance));
        }

        return result;
    }
}
