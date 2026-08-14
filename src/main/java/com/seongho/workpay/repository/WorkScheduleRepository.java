package com.seongho.workpay.repository;

import com.seongho.workpay.entity.WorkSchedule;
import com.seongho.workpay.type.StoreMemberRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, Long> {
    List<WorkSchedule> findByStoreMember_Store_IdAndStoreMember_Role(
            Long storeId,
            StoreMemberRole role
    );

    List<WorkSchedule> findByStoreMember_IdAndStoreMember_Store_Id(
            Long storeMemberId,
            Long storeId
    );

    Optional<WorkSchedule> findByIdAndStoreMember_Store_Id(
            Long scheduleId,
            Long storeId
    );
    Optional<WorkSchedule> findByIdAndStoreMember_Store_IdAndStoreMember_Member_Id(
            Long scheduleId,
            Long storeId,
            Long memberId
    );
    Optional<WorkSchedule> findByIdAndStoreMember_Id(
            Long workScheduleId,
            Long storeMemberId
    );
}
