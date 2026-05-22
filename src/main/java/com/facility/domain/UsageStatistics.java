package com.facility.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 이용 통계 엔티티 - usage_statistics 테이블과 매핑
 * 매일 자정에 자동으로 전날 통계를 집계해서 저장
 */
@Entity
@Table(name = "usage_statistics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsageStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어떤 시설의 통계인지
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facility_id", nullable = false)
    private Facility facility;

    @Column(name = "statistics_date", nullable = false)
    private LocalDate statisticsDate; // 통계 날짜 (어느 날의 통계인지)

    @Column(name = "total_reservations")
    @Builder.Default
    private int totalReservations = 0; // 총 예약 건수

    @Column(name = "confirmed_reservations")
    @Builder.Default
    private int confirmedReservations = 0; // 승인된 예약 수

    @Column(name = "canceled_reservations")
    @Builder.Default
    private int canceledReservations = 0; // 취소된 예약 수

    @Column(name = "total_users")
    @Builder.Default
    private int totalUsers = 0; // 총 이용자 수

    // 가동률 = 승인된 예약 / 전체 운영 가능 슬롯 * 100
    @Column(name = "utilization_rate")
    @Builder.Default
    private double utilizationRate = 0.0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
