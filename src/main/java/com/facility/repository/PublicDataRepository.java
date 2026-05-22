package com.facility.repository;

import com.facility.domain.PublicData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

/**
 * 공공데이터 Repository - DB 접근 계층
 */
public interface PublicDataRepository extends JpaRepository<PublicData, Long> {

    // 파싱 실패한 데이터 조회 (재처리 스케줄러에서 사용)
    List<PublicData> findByParsedFalse();

    // 데이터 타입별 조회 (LIBRARY, SPORTS 등)
    List<PublicData> findByDataType(String dataType);

    // 파싱 안 된 데이터 개수 (모니터링용)
    @Query("SELECT COUNT(p) FROM PublicData p WHERE p.parsed = false")
    long countUnparsedData();
}
