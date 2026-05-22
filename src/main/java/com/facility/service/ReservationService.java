package com.facility.service;

import com.facility.domain.Facility;
import com.facility.domain.Reservation;
import com.facility.domain.User;
import com.facility.dto.ReservationRequest;
import com.facility.repository.FacilityRepository;
import com.facility.repository.ReservationRepository;
import com.facility.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 예약 서비스 - 예약 생성, 취소, 관리
 *
 * 핵심 로직: 중복 예약 방지 (동시성 문제 해결)
 * - @Transactional + 중복 체크 쿼리 조합으로 처리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final FacilityRepository facilityRepository;
    private final UserRepository userRepository;

    /**
     * 예약 생성 - 핵심 로직!
     *
     * @Transactional: 중복 체크 → 예약 생성이 원자적으로 실행됨
     * (중간에 오류 나면 전체 롤백)
     */
    @Transactional
    public Reservation createReservation(ReservationRequest request, String username) {
        // 1. 사용자와 시설 조회
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        Facility facility = facilityRepository.findById(request.getFacilityId())
                .orElseThrow(() -> new IllegalArgumentException("시설을 찾을 수 없습니다."));

        // 2. 시설 이용 가능 여부 체크
        if (!"AVAILABLE".equals(facility.getStatus())) {
            throw new IllegalStateException("현재 이용할 수 없는 시설입니다.");
        }

        // 3. 시간 중복 체크 (핵심!)
        // 같은 날짜, 같은 시설에 시간이 겹치는 예약이 있으면 예외 발생
        List<Reservation> overlapping = reservationRepository.findOverlappingReservations(
                request.getFacilityId(),
                request.getReservationDate(),
                request.getStartTime(),
                request.getEndTime()
        );

        if (!overlapping.isEmpty()) {
            throw new IllegalStateException("해당 시간대에 이미 예약이 존재합니다.");
        }

        // 4. 예약 생성 및 저장
        Reservation reservation = Reservation.builder()
                .facility(facility)
                .user(user)
                .reservationDate(request.getReservationDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .numberOfPeople(request.getNumberOfPeople())
                .purpose(request.getPurpose())
                .status("PENDING") // 처음엔 승인 대기 상태
                .build();

        Reservation saved = reservationRepository.save(reservation);
        log.info("예약 생성 완료 - 예약ID: {}, 시설: {}, 사용자: {}",
                saved.getId(), facility.getName(), username);
        return saved;
    }

    /**
     * 내 예약 목록 조회
     */
    @Transactional(readOnly = true)
    public Page<Reservation> getMyReservations(String username, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return reservationRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
    }

    /**
     * 예약 취소 (본인만 가능)
     */
    @Transactional
    public void cancelReservation(Long reservationId, String username) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));

        // 본인 확인
        if (!reservation.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("본인의 예약만 취소할 수 있습니다.");
        }

        // 이미 취소된 예약 체크
        if ("CANCELED".equals(reservation.getStatus())) {
            throw new IllegalStateException("이미 취소된 예약입니다.");
        }

        reservation.cancel();
        reservationRepository.save(reservation);
        log.info("예약 취소 완료 - 예약ID: {}", reservationId);
    }

    /**
     * 예약 승인 (관리자 전용)
     */
    @Transactional
    public void approveReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));
        reservation.confirm();
        reservationRepository.save(reservation);
        log.info("예약 승인 완료 - 예약ID: {}", reservationId);
    }

    /**
     * 예약 거부 (관리자 전용)
     */
    @Transactional
    public void rejectReservation(Long reservationId, String memo) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("예약을 찾을 수 없습니다."));
        reservation.reject(memo);
        reservationRepository.save(reservation);
        log.info("예약 거부 완료 - 예약ID: {}", reservationId);
    }

    /**
     * 승인 대기 목록 (관리자 전용)
     */
    @Transactional(readOnly = true)
    public List<Reservation> getPendingReservations() {
        return reservationRepository.findByStatusOrderByCreatedAtAsc("PENDING");
    }

    /**
     * 전체 예약 목록 (관리자 전용)
     */
    @Transactional(readOnly = true)
    public Page<Reservation> getAllReservations(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return reservationRepository.findAll(pageable);
    }
}
