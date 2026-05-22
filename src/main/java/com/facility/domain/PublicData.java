package com.facility.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * 공공데이터 원본 엔티티 - public_data 테이블과 매핑
 *
 * data.go.kr API에서 받아온 원본 JSON을 그대로 저장하는 테이블
 * 파싱 실패 시 원본 데이터가 남아있어 재처리 가능
 */
@Entity
@Table(name = "public_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 데이터 타입: LIBRARY(도서관), SPORTS(체육시설), PARKING(주차장)
    @Column(name = "data_type", length = 20)
    private String dataType;

    @Column(name = "facility_name", length = 100)
    private String facilityName; // 시설명

    @Column(name = "address", length = 200)
    private String address; // 주소

    @Column(name = "contact", length = 20)
    private String contact; // 연락처

    // API 응답 원본 JSON 전체를 TEXT로 저장
    // 파싱 실패해도 원본이 남아있어 나중에 재처리 가능
    @Column(name = "raw_data", columnDefinition = "TEXT")
    private String rawData;

    // 파싱 성공 여부 (false면 재처리 대상)
    @Column(name = "parsed")
    @Builder.Default
    private boolean parsed = false;

    // 연결된 시설 ID (파싱 후 facilities 테이블과 연결)
    @Column(name = "facility_id")
    private Long facilityId;

    @Column(name = "collected_at")
    private LocalDateTime collectedAt; // 데이터 수집 시간

    @Column(name = "processed_at")
    private LocalDateTime processedAt; // 파싱 처리 시간

    @Column(name = "error_message", length = 500)
    private String errorMessage; // 파싱 실패 사유

    // 파싱 완료 처리
    public void markAsParsed() {
        this.parsed = true;
        this.processedAt = LocalDateTime.now();
        this.errorMessage = null;
    }

    // 파싱 실패 처리
    public void markAsParsingFailed(String message) {
        this.parsed = false;
        this.errorMessage = message;
    }
}
