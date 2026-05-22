package com.facility.controller;

import com.facility.domain.Facility;
import com.facility.dto.FacilityRequest;
import com.facility.service.FacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 시설 컨트롤러 - 시설 조회, 검색, 관리 API
 */
@RestController
@RequestMapping("/api/facilities")
@RequiredArgsConstructor
public class FacilityController {

    private final FacilityService facilityService;

    /**
     * 시설 목록 조회 (페이징)
     * GET /api/facilities?page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<Facility>> getFacilities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(facilityService.getFacilities(page, size));
    }

    /**
     * 시설 상세 조회
     * GET /api/facilities/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Facility> getFacility(@PathVariable Long id) {
        return ResponseEntity.ok(facilityService.getFacility(id));
    }

    /**
     * 시설 검색
     * GET /api/facilities/search?keyword=도서관&type=LIBRARY
     */
    @GetMapping("/search")
    public ResponseEntity<Page<Facility>> searchFacilities(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(facilityService.searchFacilities(keyword, type, status, page, size));
    }

    /**
     * 인기 시설 TOP 5
     * GET /api/facilities/popular
     */
    @GetMapping("/popular")
    public ResponseEntity<List<Facility>> getPopularFacilities() {
        return ResponseEntity.ok(facilityService.getPopularFacilities());
    }

    /**
     * 시설 생성 (관리자 전용)
     * POST /api/facilities
     * @PreAuthorize: 관리자(ROLE_ADMIN)만 접근 가능
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Facility> createFacility(@RequestBody FacilityRequest request) {
        return ResponseEntity.ok(facilityService.createFacility(request));
    }

    /**
     * 시설 수정 (관리자 전용)
     * PUT /api/facilities/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Facility> updateFacility(@PathVariable Long id, @RequestBody FacilityRequest request) {
        return ResponseEntity.ok(facilityService.updateFacility(id, request));
    }

    /**
     * 시설 삭제 (관리자 전용)
     * DELETE /api/facilities/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFacility(@PathVariable Long id) {
        facilityService.deleteFacility(id);
        return ResponseEntity.ok().build();
    }
}
