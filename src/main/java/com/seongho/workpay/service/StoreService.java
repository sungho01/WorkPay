package com.seongho.workpay.service;

import com.seongho.workpay.dto.StoreRequestDto;
import com.seongho.workpay.dto.StoreResponseDto;
import com.seongho.workpay.entity.Member;
import com.seongho.workpay.entity.Store;
import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.repository.MemberRepository;
import com.seongho.workpay.repository.StoreMemberRepository;
import com.seongho.workpay.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoreService {
    private final MemberRepository memberRepository;
    private final StoreRepository storeRepository;
    private final StoreMemberRepository storeMemberRepository;

    private String generateUniqueInviteCode() {
        String inviteCode;

        do {
            inviteCode = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();
        } while (storeRepository.existsByInviteCode(inviteCode));

        return inviteCode;
    }

    @Transactional
    public StoreResponseDto createStore(Long memberId, StoreRequestDto requestDto){
        Member owner = memberRepository.findById(memberId)
                .orElseThrow(()  -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        String inviteCode = generateUniqueInviteCode();

        Store store = new Store(
                requestDto.getName(),
                inviteCode,
                requestDto.getAddress(),
                requestDto.getPhoneNumber(),
                requestDto.getBusinessNumber(),
                requestDto.getPayDay()
        );
        storeRepository.save(store);

        StoreMember storeOwner = StoreMember.createOwner(store, owner);
        storeMemberRepository.save(storeOwner);

        return new StoreResponseDto(store.getId(), store.getName(), store.getInviteCode());
    }
}
