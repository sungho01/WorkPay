package com.seongho.workpay.service;

import com.seongho.workpay.dto.PayrollResponseDto;
import com.seongho.workpay.entity.Attendance;
import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.repository.AttendanceRepository;
import com.seongho.workpay.repository.StoreMemberRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PayrollService {
    private final StoreMemberRepository storeMemberRepository;
    private final AttendanceRepository attendanceRepository;

    @Transactional(readOnly = true)
    public List<PayrollResponseDto> getStorePayrolls(Long ownerId, Long storeId, LocalDate startDate, LocalDate endDate){
        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(()-> new IllegalArgumentException("해당 매장 사장만 조회할 수 있습니다."));

        if(m.getRole() != StoreMemberRole.OWNER){
            throw new IllegalArgumentException("해당 매장 사장만 조회할 수 있습니다.");
        }

        List<Attendance> attendances = attendanceRepository
                .findByStoreMember_Store_IdAndStatusAndWorkDateBetweenOrderByWorkDateAsc(storeId, AttendanceStatus.APPROVED, startDate, endDate);

        List<StoreMember> workers = storeMemberRepository
                .findByStore_IdAndRoleAndStatus(storeId, StoreMemberRole.WORKER, StoreMemberStatus.ACTIVE);

        HashMap<Long, Long> workMinutesMap = new HashMap<>();

        for(StoreMember worker : workers){
            workMinutesMap.put(
                    worker.getId(),
                    0L
            );
        }

        for(Attendance attendance : attendances){
            Long storeMemberId = attendance.getStoreMember().getId();
            LocalDate workDate = attendance.getWorkDate();
            LocalDateTime start = LocalDateTime.of(workDate, attendance.getApprovedStartTime());
            LocalDateTime end = LocalDateTime.of(workDate, attendance.getApprovedEndTime());

            if(attendance.getApprovedEndTime().isBefore(attendance.getApprovedStartTime())){
                end = end.plusDays(1);
            }

            long workMinutes = Duration.between(start, end).toMinutes();
            if(attendance.getApprovedBreakMinutes() != null){
                workMinutes -= attendance.getApprovedBreakMinutes();
            }

            workMinutesMap.put(
                    storeMemberId,
                    workMinutesMap.getOrDefault(storeMemberId, 0L) + workMinutes
            );
        }
        List<PayrollResponseDto> result = new ArrayList<>();

        for(Map.Entry<Long, Long> entry : workMinutesMap.entrySet()){
            Long storeMemberId = entry.getKey();
            Long totalWorkMinutes = entry.getValue();

            StoreMember storeMember = storeMemberRepository.findByIdAndStore_Id(storeMemberId, storeId).orElseThrow(()-> new IllegalArgumentException("해당 매장 직원만 조회할 수 있습니다."));
            String workerName = storeMember.getMember().getName();
            Integer hourlyWage = storeMember.getHourlyWage();
            Long totalPay = totalWorkMinutes * hourlyWage / 60;

            result.add(new PayrollResponseDto(
                    storeMemberId,
                    workerName,
                    hourlyWage,
                    totalPay,
                    totalWorkMinutes,
                    startDate,
                    endDate
            ));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public PayrollResponseDto getMyPayroll(Long memberId, Long storeId, LocalDate startDate, LocalDate endDate){
        StoreMember m = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId).orElseThrow(()-> new IllegalArgumentException("해당 매장 직원만 조회할 수 있습니다."));

        if(m.getRole() != StoreMemberRole.WORKER || m.getStatus() != StoreMemberStatus.ACTIVE){
            throw new IllegalArgumentException("해당 매장 직원만 조회할 수 있습니다.");
        }

        List<Attendance> attendances = attendanceRepository
                .findByStoreMember_IdAndStatusAndWorkDateBetweenOrderByWorkDateAsc(m.getId(), AttendanceStatus.APPROVED, startDate, endDate);

        long totalWorkMinutes = 0L;

        for(Attendance attendance : attendances){
            LocalDate workDate = attendance.getWorkDate();
            LocalDateTime start = LocalDateTime.of(workDate, attendance.getApprovedStartTime());
            LocalDateTime end = LocalDateTime.of(workDate, attendance.getApprovedEndTime());

            if(attendance.getApprovedEndTime().isBefore(attendance.getApprovedStartTime())){
                end = end.plusDays(1);
            }

            long workMinutes = Duration.between(start, end).toMinutes();

            if(attendance.getApprovedBreakMinutes() != null){
                workMinutes -= attendance.getApprovedBreakMinutes();
            }

            totalWorkMinutes += workMinutes;
        }


        PayrollResponseDto result = new PayrollResponseDto(
                m.getId(),
                m.getMember().getName(),
                m.getHourlyWage(),
                totalWorkMinutes * m.getHourlyWage() / 60,
                totalWorkMinutes,
                startDate,
                endDate
        );

        return result;
    }
}
