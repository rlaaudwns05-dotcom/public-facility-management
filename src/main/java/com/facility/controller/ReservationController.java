package com.facility.controller;

import com.facility.domain.Reservation;
import com.facility.dto.ReservationRequest;
import com.facility.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 예약 컨트롤러 - 예약 생성, 취소, 관리 API
 *
 * @AuthenticationPrincipal: 현재 로그인한 사용자 정보를 파라미터로 받음
 */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /**
     * 예약 생성 (로그인 필요)
     * POST /api/reservations
     */
    @PostMapping
    public ResponseEntity<?> createReservation(
            @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Reservation reservation = reservationService.createReservation(request, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("reservationId", reservation.getId(), "message", "예약이 완료되었습니다."));
        } catch (IllegalStateException e) {
            // 중복 예약 등 비즈니스 로직 오류
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 내 예약 목록 (로그인 필요)
     * GET /api/reservations/my
     */
    @GetMapping("/my")
    public ResponseEntity<Page<Reservation>> getMyReservations(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservationService.getMyReservations(userDetails.getUsername(), page, size));
    }

    /**
     * 예약 취소 (본인만 가능)
     * DELETE /api/reservations/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            reservationService.cancelReservation(id, userDetails.getUsername());
            return ResponseEntity.ok(Map.of("message", "예약이 취소되었습니다."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 예약 승인 (관리자 전용)
     * POST /api/reservations/{id}/approve
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveReservation(@PathVariable Long id) {
        reservationService.approveReservation(id);
        return ResponseEntity.ok(Map.of("message", "예약이 승인되었습니다."));
    }

    /**
     * 예약 거부 (관리자 전용)
     * POST /api/reservations/{id}/reject
     */
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> rejectReservation(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        reservationService.rejectReservation(id, body.get("memo"));
        return ResponseEntity.ok(Map.of("message", "예약이 거부되었습니다."));
    }

    /**
     * 승인 대기 목록 (관리자 전용)
     * GET /api/reservations/pending
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Reservation>> getPendingReservations() {
        return ResponseEntity.ok(reservationService.getPendingReservations());
    }

    /**
     * 전체 예약 목록 (관리자 전용)
     * GET /api/reservations/all
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<Reservation>> getAllReservations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reservationService.getAllReservations(page, size));
    }
}
