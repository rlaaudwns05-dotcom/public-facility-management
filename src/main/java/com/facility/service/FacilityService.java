package com.facility.service;

import com.facility.domain.Facility;
import com.facility.dto.FacilityRequest;
import com.facility.repository.FacilityRepository;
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
 * 시설 서비스 - 시설 CRUD 및 검색 처리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FacilityService {

    private final FacilityRepository facilityRepository;

    /**
     * 시설 목록 조회 (페이징)
     * 한 번에 모든 데이터를 가져오면 느리므로 페이징 처리
     * 10개씩 나눠서 조회
     */
    @Transactional(readOnly = true)
    public Page<Facility> getFacilities(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return facilityRepository.findByStatus("AVAILABLE", pageable);
    }

    /**
     * 시설 검색 - 키워드 + 종류 + 상태 복합 검색
     */
    @Transactional(readOnly = true)
    public Page<Facility> searchFacilities(String keyword, String type, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return facilityRepository.searchWithFilters(type, status, keyword, pageable);
    }

    /**
     * 시설 상세 조회
     */
    @Transactional(readOnly = true)
    public Facility getFacility(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("시설을 찾을 수 없습니다. ID: " + id));
    }

    /**
     * 인기 시설 TOP 5
     */
    @Transactional(readOnly = true)
    public List<Facility> getPopularFacilities() {
        Pageable top5 = PageRequest.of(0, 5);
        return facilityRepository.findPopularFacilities(top5);
    }

    /**
     * 시설 생성 (관리자 전용)
     */
    @Transactional
    public Facility createFacility(FacilityRequest request) {
        Facility facility = Facility.builder()
                .name(request.getName())
                .type(request.getType())
                .address(request.getAddress())
                .capacity(request.getCapacity())
                .operatingHours(request.getOperatingHours())
                .contact(request.getContact())
                .status("AVAILABLE")
                .build();

        Facility saved = facilityRepository.save(facility);
        log.info("시설 생성 완료 - 이름: {}", saved.getName());
        return saved;
    }

    /**
     * 시설 수정 (관리자 전용)
     */
    @Transactional
    public Facility updateFacility(Long id, FacilityRequest request) {
        Facility facility = getFacility(id);
        facility.setName(request.getName());
        facility.setType(request.getType());
        facility.setAddress(request.getAddress());
        facility.setCapacity(request.getCapacity());
        facility.setOperatingHours(request.getOperatingHours());
        facility.setContact(request.getContact());
        facility.setStatus(request.getStatus());
        return facilityRepository.save(facility);
    }

    /**
     * 시설 삭제 (관리자 전용)
     */
    @Transactional
    public void deleteFacility(Long id) {
        facilityRepository.deleteById(id);
        log.info("시설 삭제 완료 - ID: {}", id);
    }
}
