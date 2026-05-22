package com.facility.scheduler;

import com.facility.service.PublicDataService;
import com.facility.service.ReservationService;
import com.facility.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 자동 작업 스케줄러
 *
 * @Scheduled: 지정한 시간에 자동으로 메서드를 실행
 * cron 표현식: "초 분 시 일 월 요일"
 *
 * 예) "0 0 2 * * *" = 매일 2시 0분 0초
 *     "0 0 0 * * *" = 매일 자정(0시)
 *     "0 0 * * * *" = 매시간 정각
 *     "0 0 0 * * SUN" = 매주 일요일 자정
 *
 * FacilityApplication.java에 @EnableScheduling이 있어야 동작함
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataCollectionScheduler {

    private final PublicDataService publicDataService;
    private final StatisticsService statisticsService;

    // =============================================
    // 1. 매일 새벽 2시 - 공공데이터 자동 수집
    // =============================================

    /**
     * 매일 새벽 2시에 data.go.kr에서 시설 정보를 자동으로 수집
     * WebClient → API 호출 → JSON 파싱 → DB 저장
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void collectPublicData() {
        log.info("===== [스케줄러] 공공데이터 자동 수집 시작 - 새벽 2시 =====");

        // 도서관 데이터 수집
        publicDataService.collectLibraryData();

        // 체육시설 데이터 수집
        publicDataService.collectSportsData();

        log.info("===== [스케줄러] 공공데이터 자동 수집 완료 =====");
    }

    // =============================================
    // 2. 매일 새벽 3시 - 파싱 실패 데이터 재처리
    // =============================================

    /**
     * 새벽 2시 수집 중 파싱 실패한 데이터를 1시간 뒤 재시도
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void retryFailedData() {
        log.info("===== [스케줄러] 파싱 실패 데이터 재처리 시작 =====");
        publicDataService.retryFailedData();
        log.info("===== [스케줄러] 파싱 실패 데이터 재처리 완료 =====");
    }

    // =============================================
    // 3. 매일 자정 - 전날 이용 통계 자동 생성
    // =============================================

    /**
     * 매일 자정에 전날 예약 데이터를 집계해서 통계 저장
     * 관리자 대시보드에서 이 통계를 조회함
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void generateDailyStatistics() {
        log.info("===== [스케줄러] 일일 통계 자동 생성 시작 - 자정 =====");
        statisticsService.generateDailyStatistics();
        log.info("===== [스케줄러] 일일 통계 자동 생성 완료 =====");
    }
}
