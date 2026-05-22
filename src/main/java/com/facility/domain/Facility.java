package com.facility.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 시설 엔티티 - facilities 테이블과 매핑
 * 도서관, 체육관 등 공공시설 정보를 저장
 */
@Entity
@Table(name = "facilities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name; // 시설명

    // 시설 종류: LIBRARY(도서관), SPORTS_CENTER(체육관), PARKING(주차장)
    @Column(nullable = false, length = 30)
    private String type;

    @Column(length = 200)
    private String address; // 주소

    private Double latitude;  // 위도 (지도 표시용)
    private Double longitude; // 경도 (지도 표시용)

    private Integer capacity; // 수용 인원

    @Column(name = "operating_hours", length = 100)
    private String operatingHours; // 운영 시간 (예: "09:00-18:00")

    @Column(length = 20)
    private String contact; // 연락처

    // 시설 상태: AVAILABLE(이용가능), UNDER_MAINTENANCE(점검중), CLOSED(폐쇄)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "AVAILABLE";

    @Column(name = "public_data_id")
    private Long publicDataId; // 공공데이터 원본 ID (연결 추적용)

    // 이 시설의 예약 목록 (1:N 관계)
    // LAZY: 시설 조회 시 예약은 바로 가져오지 않음 (성능 최적화)
    @OneToMany(mappedBy = "facility", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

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
