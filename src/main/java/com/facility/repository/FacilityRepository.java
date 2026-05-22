package com.facility.repository;

import com.facility.domain.Facility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * 시설 Repository - DB 접근 계층
 */
public interface FacilityRepository extends JpaRepository<Facility, Long> {

    // 이용 가능한 시설만 조회 (페이징 처리)
    Page<Facility> findByStatus(String status, Pageable pageable);

    // 시설 종류별 조회
    List<Facility> findByType(String type);

    // 키워드로 시설명 또는 주소 검색 (LIKE 검색)
    // %keyword% 형태로 검색
    @Query("SELECT f FROM Facility f WHERE " +
           "f.name LIKE %:keyword% OR f.address LIKE %:keyword%")
    Page<Facility> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // 종류 + 상태 + 키워드 복합 검색
    @Query("SELECT f FROM Facility f WHERE " +
           "(:type IS NULL OR f.type = :type) AND " +
           "(:status IS NULL OR f.status = :status) AND " +
           "(:keyword IS NULL OR f.name LIKE %:keyword% OR f.address LIKE %:keyword%)")
    Page<Facility> searchWithFilters(
            @Param("type") String type,
            @Param("status") String status,
            @Param("keyword") String keyword,
            Pageable pageable);

    // 예약 건수 기준 인기 시설 TOP N 조회
    @Query("SELECT f FROM Facility f " +
           "LEFT JOIN f.reservations r " +
           "WHERE r.status = 'CONFIRMED' " +
           "GROUP BY f " +
           "ORDER BY COUNT(r) DESC")
    List<Facility> findPopularFacilities(Pageable pageable);
}
