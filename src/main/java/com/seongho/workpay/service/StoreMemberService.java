package com.seongho.workpay.service;

import com.seongho.workpay.dto.*;
import com.seongho.workpay.entity.Member;
import com.seongho.workpay.entity.Store;
import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.repository.MemberRepository;
import com.seongho.workpay.repository.StoreMemberRepository;
import com.seongho.workpay.repository.StoreRepository;
import com.seongho.workpay.type.StoreMemberRole;
import com.seongho.workpay.type.StoreMemberStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StoreMemberService {

    @Value("${minimum-hourly-wage}")
    private int minimumHourlyWage;

    private final MemberRepository memberRepository;
    private final StoreRepository storeRepository;
    private final StoreMemberRepository storeMemberRepository;

    private StoreMember validateOwnerAndWorker(Long ownerId, Long storeMemberId, Long storeId){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));
        StoreMember worker = storeMemberRepository.findByIdAndStore_Id(storeMemberId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장 직원이 아닙니다."));

        if (owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("매장 관리자만 조회할 수 있습니다.");
        }
        if (worker.getRole() != StoreMemberRole.WORKER) {
            throw new IllegalArgumentException("매장 직원만 승인가능합니다.");
        }

        return worker;
    }

    @Transactional
    public StoreMemberResponseDto joinWorker(Long memberId, StoreMemberRequestDto requestDto){
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        Store store = storeRepository.findByInviteCode(requestDto.getInviteCode())
                .orElseThrow(() -> new IllegalArgumentException("잘못된 초대 코드입니다."));

        if (storeMemberRepository.findByMember_IdAndStore_Id(memberId, store.getId()).isPresent()) {
            throw new IllegalArgumentException("이미 참여한 매장입니다.");
        }

        if (requestDto.getHourlyWage() == null || requestDto.getHourlyWage() < minimumHourlyWage) {
            throw new IllegalArgumentException("시급은 최저시급 이상이어야 합니다.");
        }

        StoreMember worker = StoreMember.createWorkerPending(store, member, requestDto.getHourlyWage());
        storeMemberRepository.save(worker);

        return new StoreMemberResponseDto(worker.getStore().getName(), worker.getStatus());
    }

    @Transactional
    public Page<PendingStoreMemberResponseDto> getPendingWorkers(Long ownerId, Long storeId, Pageable pageable){
        StoreMember owner = storeMemberRepository.findByMember_IdAndStore_Id(ownerId, storeId).orElseThrow(() -> new IllegalArgumentException("해당 매장에 대한 접근 권한이 없습니다."));

        if (owner.getRole() != StoreMemberRole.OWNER) {
            throw new IllegalArgumentException("매장 관리자만 조회할 수 있습니다.");
        }

        Page<StoreMember> workers = storeMemberRepository.findByStore_IdAndRoleAndStatus(owner.getStore().getId(), StoreMemberRole.WORKER, StoreMemberStatus.PENDING, pageable);

        return workers.map(worker ->
                new PendingStoreMemberResponseDto(
                        worker.getId(),
                        worker.getMember().getName(),
                        worker.getMember().getPhoneNumber(),
                        worker.getStatus()
                )
        );
    }

    @Transactional
    public MessageResponseDto approveWorker(Long ownerId, Long storeMemberId, Long storeId){
        StoreMember worker = validateOwnerAndWorker(ownerId, storeMemberId, storeId);
        worker.approve();

        return new MessageResponseDto("직원 신청을 승인했습니다.");
    }

    @Transactional
    public MessageResponseDto rejectWorker(Long ownerId, Long storeMemberId, Long storeId){
        StoreMember worker = validateOwnerAndWorker(ownerId, storeMemberId, storeId);
        worker.reject();
        return new MessageResponseDto("직원 신청을 거절했습니다.");
    }

    @Transactional
    public MessageResponseDto deactivateWorker(Long ownerId, Long storeMemberId, Long storeId){
        StoreMember worker = validateOwnerAndWorker(ownerId, storeMemberId, storeId);
        worker.deactivate();

        return new MessageResponseDto("직원을 비활성화했습니다.");
    }

    @Transactional
    public MessageResponseDto changeHourlyWage(Long ownerId, Long storeMemberId, Long storeId, ChangeHourlyWageRequestDto requestDto){
        StoreMember worker = validateOwnerAndWorker(ownerId, storeMemberId, storeId);
        if(requestDto.getHourlyWage() < minimumHourlyWage){
            throw new IllegalArgumentException("시급은 최저시급 이상이어야 합니다.");
        }
        worker.changeHourlyWage(requestDto.getHourlyWage());

        return new MessageResponseDto("시급을 변경했습니다.");
    }
}
