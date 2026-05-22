package com.facility.controller;

import com.facility.domain.UsageStatistics;
import com.facility.service.PublicDataService;
import com.facility.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 관리자 컨트롤러 - 대시보드, 통계, 공공데이터 수동 수집
 *
 * @PreAuthorize("hasRole('ADMIN')"): 모든 엔드포인트에 관리자 권한 필요
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')") // 이 컨트롤러 전체가 관리자 전용
@RequiredArgsConstructor
public class AdminController {

    private final StatisticsService statisticsService;
    private final PublicDataService publicDataService;

    /**
     * 대시보드 요약 정보
     * GET /api/admin/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        List<UsageStatistics> todayStats = statisticsService.getTodayStatistics();
        return ResponseEntity.ok(Map.of(
                "todayStatistics", todayStats,
                "message", "대시보드 조회 성공"
        ));
    }

    /**
     * 시설별 기간 통계 조회
     * GET /api/admin/statistics?facilityId=1&startDate=2024-01-01&endDate=2024-01-31
     */
    @GetMapping("/statistics")
    public ResponseEntity<List<UsageStatistics>> getStatistics(
            @RequestParam Long facilityId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(statisticsService.getStatistics(facilityId, startDate, endDate));
    }

    /**
     * 공공데이터 수동 수집 (관리자가 직접 실행)
     * POST /api/admin/data/collect
     * 스케줄러 외에 수동으로도 실행 가능
     */
    @PostMapping("/data/collect")
    public ResponseEntity<?> collectData() {
        publicDataService.collectLibraryData();
        publicDataService.collectSportsData();
        return ResponseEntity.ok(Map.of("message", "공공데이터 수집이 시작되었습니다."));
    }

    /**
     * 통계 수동 생성
     * POST /api/admin/statistics/generate
     */
    @PostMapping("/statistics/generate")
    public ResponseEntity<?> generateStatistics() {
        statisticsService.generateDailyStatistics();
        return ResponseEntity.ok(Map.of("message", "통계 생성이 완료되었습니다."));
    }
}
