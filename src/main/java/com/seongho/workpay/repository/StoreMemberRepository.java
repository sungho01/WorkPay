package com.seongho.workpay.repository;

import com.seongho.workpay.entity.StoreMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreMemberRepository extends JpaRepository<StoreMember, Long> {
}
