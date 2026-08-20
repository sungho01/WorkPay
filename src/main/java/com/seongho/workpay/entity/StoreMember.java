package com.seongho.workpay.entity;

import com.seongho.workpay.type.StoreMemberRole;
import com.seongho.workpay.type.StoreMemberStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "store_member",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_store_member_member_store",
                        columnNames = {"member_id", "store_id"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoreMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreMemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreMemberStatus status;

    private Integer hourlyWage;

    private StoreMember(Store store, Member member, StoreMemberRole role, StoreMemberStatus status, Integer hourlyWage) {
        this.store = store;
        this.member = member;
        this.role = role;
        this.status = status;
        this.hourlyWage = hourlyWage;
    }

    public static StoreMember createOwner(Store store, Member member) {
        return new StoreMember(store, member, StoreMemberRole.OWNER, StoreMemberStatus.ACTIVE, null);
    }

    public static StoreMember createWorkerPending(Store store, Member member, Integer hourlyWage) {
        return new StoreMember(store, member, StoreMemberRole.WORKER, StoreMemberStatus.PENDING, hourlyWage);
    }

    public void approve() {
        if (this.status != StoreMemberStatus.PENDING) {
            throw new IllegalStateException("승인 대기 상태의 멤버만 승인할 수 있습니다.");
        }
        this.status = StoreMemberStatus.ACTIVE;
    }

    public void reject() {
        if (this.status != StoreMemberStatus.PENDING) {
            throw new IllegalStateException("승인 대기 상태의 멤버만 반려할 수 있습니다.");
        }

        this.status = StoreMemberStatus.REJECTED;
    }

    public void deactivate() {
        if (this.status != StoreMemberStatus.ACTIVE) {
            throw new IllegalStateException("활성 상태의 멤버만 비활성화할 수 있습니다.");
        }

        this.status = StoreMemberStatus.INACTIVE;
    }

    public void changeHourlyWage(Integer hourlyWage){
        if (hourlyWage == null || hourlyWage <= 0) {
            throw new IllegalArgumentException("시급은 0보다 커야 합니다.");
        }

        this.hourlyWage = hourlyWage;
    }
}
