package com.facility.repository;

import com.facility.domain.UsageStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 통계 Repository - DB 접근 계층
 */
public interface UsageStatisticsRepository extends JpaRepository<UsageStatistics, Long> {

    // 특정 시설의 특정 날짜 통계 조회 (중복 저장 방지용)
    Optional<UsageStatistics> findByFacilityIdAndStatisticsDate(Long facilityId, LocalDate date);

    // 특정 기간의 시설별 통계
    List<UsageStatistics> findByFacilityIdAndStatisticsDateBetween(
            Long facilityId, LocalDate startDate, LocalDate endDate);

    // 전체 시설 특정 날짜 통계 (대시보드용)
    List<UsageStatistics> findByStatisticsDate(LocalDate date);

    // 시설별 가동률 평균 (대시보드 요약용)
    @Query("SELECT s.facility.id, AVG(s.utilizationRate) FROM UsageStatistics s " +
           "WHERE s.statisticsDate BETWEEN :startDate AND :endDate " +
           "GROUP BY s.facility.id " +
           "ORDER BY AVG(s.utilizationRate) DESC")
    List<Object[]> findAverageUtilizationByFacility(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
