package com.seongho.workpay.repository;

import com.seongho.workpay.entity.StoreMember;
import com.seongho.workpay.type.StoreMemberRole;
import com.seongho.workpay.type.StoreMemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreMemberRepository extends JpaRepository<StoreMember, Long> {
    Page<StoreMember> findByStore_IdAndRoleAndStatus(
            Long storeId,
            StoreMemberRole role,
            StoreMemberStatus status,
            Pageable pageable
    );

    Optional<StoreMember> findByMember_IdAndStore_Id(Long memberId, Long storeId);
    Optional<StoreMember> findByIdAndStore_Id(Long storeMemberId, Long storeId);

    List<StoreMember> findByStore_IdAndRoleAndStatus(
            Long storeId,
            StoreMemberRole role,
            StoreMemberStatus status
    );
}
