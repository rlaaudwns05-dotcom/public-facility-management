package com.facility.repository;

import com.facility.domain.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 예약 Repository - DB 접근 계층
 * 중복 예약 체크 쿼리가 핵심
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 내 예약 목록 조회 (최신순)
    Page<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 관리자: 특정 시설의 예약 목록
    Page<Reservation> findByFacilityIdOrderByReservationDateDesc(Long facilityId, Pageable pageable);

    // 승인 대기 중인 예약 목록 (관리자 페이지용)
    List<Reservation> findByStatusOrderByCreatedAtAsc(String status);

    /**
     * 시간 중복 예약 체크 쿼리 (핵심!)
     *
     * 같은 시설, 같은 날짜에 시간이 겹치는 예약이 있는지 확인
     * 겹치는 조건: 기존예약시작 < 새예약종료 AND 기존예약종료 > 새예약시작
     *
     * 예시: 기존 10:00-12:00 예약이 있을 때
     * - 11:00-13:00 신청 → 겹침 (거부)
     * - 12:00-14:00 신청 → 안 겹침 (허용)
     * - 09:00-11:00 신청 → 겹침 (거부)
     */
    @Query("SELECT r FROM Reservation r WHERE " +
           "r.facility.id = :facilityId AND " +
           "r.reservationDate = :date AND " +
           "r.status IN ('PENDING', 'CONFIRMED') AND " +
           "(r.startTime < :endTime AND r.endTime > :startTime)")
    List<Reservation> findOverlappingReservations(
            @Param("facilityId") Long facilityId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);

    // 특정 날짜의 시설 예약 목록 (예약 가능 시간 확인용)
    List<Reservation> findByFacilityIdAndReservationDateAndStatusIn(
            Long facilityId, LocalDate date, List<String> statuses);

    // 통계용: 특정 날짜의 예약 건수
    @Query("SELECT COUNT(r) FROM Reservation r WHERE " +
           "r.facility.id = :facilityId AND " +
           "r.reservationDate = :date AND " +
           "r.status = :status")
    long countByFacilityAndDateAndStatus(
            @Param("facilityId") Long facilityId,
            @Param("date") LocalDate date,
            @Param("status") String status);

    // 만료된 예약 자동 완료 처리용 (스케줄러에서 사용)
    // 예약 날짜+종료시간이 현재보다 이전이고 아직 CONFIRMED 상태인 것들
    @Query("SELECT r FROM Reservation r WHERE " +
           "r.status = 'CONFIRMED' AND " +
           "CONCAT(r.reservationDate, ' ', r.endTime) < :now")
    List<Reservation> findExpiredReservations(@Param("now") String now);
}
