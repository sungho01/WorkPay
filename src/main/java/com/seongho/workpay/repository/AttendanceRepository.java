package com.seongho.workpay.repository;

import com.seongho.workpay.entity.Attendance;
import com.seongho.workpay.type.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByIdAndStoreMember_Id(
            Long attendanceId,
            Long storeMemberId
    );

    Optional<Attendance> findByIdAndStoreMember_Store_Id(
            Long attendanceId,
            Long storeId
    );

    boolean existsByStatusAndStoreMember_Id(
            AttendanceStatus status,
            Long storeMemberId
    );

    List<Attendance> findByStoreMember_Store_IdAndWorkDateBetweenOrderByWorkDateAsc(
            Long storeId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Attendance> findByStoreMember_IdAndWorkDateBetweenOrderByWorkDateAsc(
            Long storeMemberId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Attendance> findByStoreMember_Store_IdAndStatusAndWorkDateBetweenOrderByWorkDateAsc(
            Long storeId,
            AttendanceStatus status,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Attendance> findByStoreMember_IdAndStatusAndWorkDateBetweenOrderByWorkDateAsc(
            Long storeMemberId,
            AttendanceStatus status,
            LocalDate startDate,
            LocalDate endDate
    );
}
