package com.seongho.workpay.service;

import com.seongho.workpay.dto.MessageResponseDto;
import com.seongho.workpay.dto.WorkScheduleRequestDto;
import com.seongho.workpay.dto.WorkScheduleResponseDto;
import com.seongho.workpay.dto.WorkScheduleUpdateRequestDto;
import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.entity.WorkSchedule;
import com.seongho.workpay.repository.StoreMemberRepository;
import com.seongho.workpay.repository.WorkScheduleRepository;
import com.seongho.workpay.type.StoreMemberRole;
import com.seongho.workpay.type.StoreMemberStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkScheduleService {

    private final WorkScheduleRepository workScheduleRepository;
    private final StoreMemberRepository storeMemberRepository;

    private StoreMember validateOwnerAndWorker(Long ownerId, Long storeMemberId, Long storeId){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));
        StoreMember worker = storeMemberRepository.findByIdAndStore_Id(storeMemberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 직원이 아닙니다."));

        if (owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("접근 권한이 없습니다.");
        }
        if (worker.getRole() != StoreMemberRole.WORKER) {
            throw new IllegalArgumentException("매장 직원만 일정 등록 가능합니다.");
        }

        return worker;
    }

    @Transactional
    public MessageResponseDto createSchedules(Long ownerId, Long storeId, Long storeMemberId, WorkScheduleRequestDto requestDto){
        StoreMember worker = validateOwnerAndWorker(ownerId, storeMemberId, storeId);

        if(worker.getStatus() != StoreMemberStatus.ACTIVE){
            throw new IllegalArgumentException("승인된 직원만 일정을 등록할 수 있습니다.");
        }

        if(requestDto.getStartTime().equals(requestDto.getEndTime())){
            throw new IllegalArgumentException("근무 시작 시간과 종료 시간은 같을 수 없습니다.");
        }

        List<WorkSchedule> scheduleList = new ArrayList<>();

        for(DayOfWeek day : requestDto.getDayOfWeeks()){
            WorkSchedule workSchedule = new WorkSchedule(worker, day, requestDto.getStartTime(), requestDto.getEndTime(), requestDto.getBreakMinutes());
            scheduleList.add(workSchedule);
        }

        workScheduleRepository.saveAll(scheduleList);

        return new MessageResponseDto("일정 등록이 완료되었습니다.");
    }
    @Transactional
    public MessageResponseDto updateSchedule(Long ownerId, Long storeId, Long workScheduleId, WorkScheduleUpdateRequestDto requestDto){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));

        if(owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("매장 관리자만 수정할 수 있습니다.");
        }

        WorkSchedule schedule = workScheduleRepository.findById(workScheduleId).orElseThrow(() -> new IllegalArgumentException("일정을 찾을 수 없습니다."));
        if(!storeId.equals(schedule.getStoreMember().getStore().getId())){
            throw new IllegalArgumentException("해당 매장의 일정이 아닙니다.");
        }

        if (requestDto.getStartTime().equals(requestDto.getEndTime())) {
            throw new IllegalArgumentException("근무 시작 시간과 종료 시간은 같을 수 없습니다.");
        }

        schedule.updateSchedule(requestDto.getDayOfWeek(), requestDto.getStartTime(), requestDto.getEndTime(), requestDto.getBreakMinutes());

        return new MessageResponseDto("일정 수정이 완료되었습니다.");
    }
    @Transactional
    public MessageResponseDto deleteSchedules(Long ownerId, Long storeId, List<Long> workScheduleIds){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));

        if(owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("매장 관리자만 삭제할 수 있습니다.");
        }

        if(workScheduleIds == null || workScheduleIds.isEmpty()){
            throw new IllegalArgumentException("삭제할 일정을 선택해주세요.");
        }

        for(Long id : workScheduleIds) {
            WorkSchedule schedule = workScheduleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("일정을 찾을 수 없습니다."));

            if(!storeId.equals(schedule.getStoreMember().getStore().getId())) {
                throw new IllegalArgumentException("해당 매장의 일정이 아닙니다.");
            }
            workScheduleRepository.delete(schedule);
        }
        return new MessageResponseDto("일정 삭제가 완료되었습니다.");
    }

    @Transactional(readOnly = true)
    public List<WorkScheduleResponseDto> getStoreSchedules(Long ownerId, Long storeId){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));

        if(owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("매장 관리자만 조회할 수 있습니다.");
        }

        List<WorkSchedule> schedules = workScheduleRepository.findByStoreMember_Store_IdAndStoreMember_Role(storeId, StoreMemberRole.WORKER);

        return schedules.stream()
                .map(WorkScheduleResponseDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkScheduleResponseDto> getWorkerSchedules(Long ownerId, Long storeId, Long storeMemberId){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));
        StoreMember worker = storeMemberRepository.findByIdAndStore_Id(storeMemberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 직원이 아닙니다."));
        if(owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("매장 관리자만 조회할 수 있습니다.");
        }

        if(worker.getRole() != StoreMemberRole.WORKER){
            throw new IllegalArgumentException("매장 직원 일정만 조회할 수 있습니다.");
        }

        List<WorkSchedule> schedules =
                workScheduleRepository.findByStoreMember_IdAndStoreMember_Store_Id(
                        storeMemberId,
                        storeId
                );

        return schedules.stream()
                .map(WorkScheduleResponseDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkScheduleResponseDto> getMySchedules(Long memberId, Long storeId) {
        StoreMember worker = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId)
                .orElseThrow(() -> new IllegalArgumentException("해당 매장 직원이 아닙니다."));

        if (worker.getRole() != StoreMemberRole.WORKER) {
            throw new IllegalArgumentException("매장 직원만 본인 일정을 조회할 수 있습니다.");
        }

        List<WorkSchedule> schedules =
                workScheduleRepository.findByStoreMember_IdAndStoreMember_Store_Id(
                        worker.getId(),
                        storeId
                );

        return schedules.stream()
                .map(WorkScheduleResponseDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkScheduleResponseDto getScheduleDetail(Long memberId, Long storeId, Long scheduleId) {
        StoreMember storeMember = storeMemberRepository.findByMember_IdAndStore_Id(memberId, storeId)
                .orElseThrow(() -> new IllegalArgumentException("해당 매장 관계자가 아닙니다."));

        WorkSchedule schedule;

        if (storeMember.getRole() == StoreMemberRole.OWNER) {
            schedule = workScheduleRepository.findByIdAndStoreMember_Store_Id(scheduleId, storeId)
                    .orElseThrow(() -> new IllegalArgumentException("접근 권한이 없는 일정입니다."));
        } else if (storeMember.getRole() == StoreMemberRole.WORKER) {
            schedule = workScheduleRepository.findByIdAndStoreMember_Store_IdAndStoreMember_Member_Id(scheduleId, storeId, memberId)
                    .orElseThrow(() -> new IllegalArgumentException("접근 권한이 없는 일정입니다."));
        } else {
            throw new IllegalArgumentException("잘못된 접근입니다.");
        }

        return WorkScheduleResponseDto.from(schedule);
    }
}
