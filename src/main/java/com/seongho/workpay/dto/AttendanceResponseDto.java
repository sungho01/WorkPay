package com.seongho.workpay.dto;

import com.seongho.workpay.entity.Attendance;
import com.seongho.workpay.type.AttendanceJudgment;
import com.seongho.workpay.type.AttendanceStatus;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
public class AttendanceResponseDto {
    private Long attendanceId;
    private Long storeMemberId;
    private String workerName;
    private LocalDate workDate;
    private LocalDateTime actualClockInTime;
    private LocalDateTime actualClockOutTime;
    private LocalTime approvedStartTime;
    private LocalTime approvedEndTime;
    private Integer approvedBreakMinutes;
    private AttendanceStatus status;
    private AttendanceJudgment judgment;
    private String rejectReason;
    private boolean modifiedByOwner;
    private String approvalComment;

    public AttendanceResponseDto(Attendance attendance) {
        this.attendanceId = attendance.getId();
        this.storeMemberId = attendance.getStoreMember().getId();
        this.workerName = attendance.getStoreMember().getMember().getName();

        this.workDate = attendance.getWorkDate();
        this.actualClockInTime = attendance.getActualClockInTime();
        this.actualClockOutTime = attendance.getActualClockOutTime();

        this.approvedStartTime = attendance.getApprovedStartTime();
        this.approvedEndTime = attendance.getApprovedEndTime();
        this.approvedBreakMinutes = attendance.getApprovedBreakMinutes();

        this.status = attendance.getStatus();
        this.judgment = attendance.getJudgment();

        this.rejectReason = attendance.getRejectReason();
        this.modifiedByOwner = attendance.isModifiedByOwner();
        this.approvalComment = attendance.getApprovalComment();
    }
}
