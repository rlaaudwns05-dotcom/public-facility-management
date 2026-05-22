package com.facility.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 예약 엔티티 - reservations 테이블과 매핑
 * 어떤 사용자가 어떤 시설을 언제 예약했는지 저장
 */
@Entity
@Table(name = "reservations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어떤 시설 예약인지 (N:1 관계 - 예약 여러 개가 시설 하나에 연결)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facility_id", nullable = false)
    private Facility facility;

    // 누가 예약했는지 (N:1 관계 - 예약 여러 개가 사용자 하나에 연결)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate; // 예약 날짜

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime; // 시작 시간

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime; // 종료 시간

    @Column(name = "number_of_people")
    private Integer numberOfPeople; // 이용 인원

    @Column(length = 200)
    private String purpose; // 이용 목적

    // 예약 상태
    // PENDING: 승인 대기, CONFIRMED: 승인됨, CANCELED: 취소됨, COMPLETED: 이용완료, REJECTED: 거부됨
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "admin_memo", length = 200)
    private String adminMemo; // 관리자 메모 (거부 사유 등)

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "canceled_at")
    private LocalDateTime canceledAt; // 취소 시간

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // 예약 취소 처리 메서드
    public void cancel() {
        this.status = "CANCELED";
        this.canceledAt = LocalDateTime.now();
    }

    // 예약 승인 처리 메서드
    public void confirm() {
        this.status = "CONFIRMED";
    }

    // 예약 거부 처리 메서드
    public void reject(String memo) {
        this.status = "REJECTED";
        this.adminMemo = memo;
    }

    // 이용 완료 처리 메서드
    public void complete() {
        this.status = "COMPLETED";
    }
}
