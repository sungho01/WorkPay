package com.seongho.workpay.repository;

import com.seongho.workpay.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {
    boolean existsByInviteCode(String inviteCode);
    Optional<Store> findByInviteCode(String inviteCode);
}
