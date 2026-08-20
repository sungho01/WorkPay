package com.seongho.workpay.entity;

import com.seongho.workpay.type.AttendanceJudgment;
import com.seongho.workpay.type.AttendanceStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_member_id", nullable = false)
    private StoreMember storeMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schedule_id")
    private WorkSchedule workSchedule;

    @Column(nullable = false)
    private LocalDate workDate;

    @Column(nullable = false)
    private LocalDateTime actualClockInTime;
    private LocalDateTime actualClockOutTime;

    private LocalTime approvedStartTime;
    private LocalTime approvedEndTime;
    private Integer approvedBreakMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status;

    @Enumerated(EnumType.STRING)
    private AttendanceJudgment judgment;

    private String rejectReason;
    private boolean modifiedByOwner;
    private String approvalComment;

    private Attendance(StoreMember storeMember,  WorkSchedule workSchedule, LocalDate workDate, LocalDateTime actualClockInTime){
        this.storeMember = storeMember;
        this.workSchedule = workSchedule;
        this.workDate = workDate;
        this.actualClockInTime = actualClockInTime;
        this.status = AttendanceStatus.CLOCKED_IN;
        this.modifiedByOwner = false;
    }

    public static Attendance createClockIn(StoreMember storeMember,  WorkSchedule workSchedule, LocalDate workDate, LocalDateTime actualClockInTime){
        return new Attendance(storeMember,  workSchedule, workDate, actualClockInTime);
    }

    public void clockOut(LocalDateTime actualClockOutTime, AttendanceJudgment judgment){
        if (this.status != AttendanceStatus.CLOCKED_IN) {
            throw new IllegalStateException("출근 상태일 때만 퇴근할 수 있습니다.");
        }
        this.actualClockOutTime = actualClockOutTime;
        this.status = AttendanceStatus.PENDING_APPROVAL;
        this.judgment = judgment;
    }

    public void approve(LocalTime approvedStartTime, LocalTime approvedEndTime, Integer approvedBreakMinutes, String approvalComment){
        if (this.status != AttendanceStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("승인 대기 상태의 출퇴근 기록만 승인할 수 있습니다.");
        }

        LocalTime actualStartTime = this.actualClockInTime.toLocalTime().truncatedTo(ChronoUnit.MINUTES);
        LocalTime actualEndTime = this.actualClockOutTime.toLocalTime().truncatedTo(ChronoUnit.MINUTES);

        int defaultBreakMinutes = 0;

        if (this.workSchedule != null && this.workSchedule.getBreakMinutes() != null) {
            defaultBreakMinutes = this.workSchedule.getBreakMinutes();
        }

        int finalApprovedBreakMinutes;

        if (approvedBreakMinutes != null) {
            finalApprovedBreakMinutes = approvedBreakMinutes;
        } else {
            finalApprovedBreakMinutes = defaultBreakMinutes;
        }

        this.approvedStartTime = approvedStartTime;
        this.approvedEndTime = approvedEndTime;
        this.approvedBreakMinutes = finalApprovedBreakMinutes;

        this.modifiedByOwner =
                !actualStartTime.equals(approvedStartTime)
                        || !actualEndTime.equals(approvedEndTime)
                        || defaultBreakMinutes != finalApprovedBreakMinutes;

        this.status = AttendanceStatus.APPROVED;
        this.approvalComment = approvalComment;
    }

    public void reject(String reason){
        if (this.status != AttendanceStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("승인 대기 상태의 출퇴근 기록만 반려할 수 있습니다.");
        }
        this.status = AttendanceStatus.REJECTED;
        this.rejectReason = reason;
    }
}
