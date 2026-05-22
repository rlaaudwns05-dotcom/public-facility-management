package com.facility.service;

import com.facility.domain.Facility;
import com.facility.domain.UsageStatistics;
import com.facility.repository.FacilityRepository;
import com.facility.repository.ReservationRepository;
import com.facility.repository.UsageStatisticsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 통계 서비스 - 이용 통계 자동 생성 및 조회
 *
 * 스케줄러(DataCollectionScheduler)가 매일 자정에 이 메서드를 호출해서
 * 전날 통계를 자동으로 생성함
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final UsageStatisticsRepository statisticsRepository;
    private final FacilityRepository facilityRepository;
    private final ReservationRepository reservationRepository;

    /**
     * 전날 통계 자동 생성 (스케줄러에서 매일 자정 호출)
     * 모든 시설에 대해 전날 예약 데이터를 집계해서 저장
     */
    @Transactional
    public void generateDailyStatistics() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("통계 생성 시작 - 날짜: {}", yesterday);

        List<Facility> facilities = facilityRepository.findAll();

        for (Facility facility : facilities) {
            generateStatisticsForFacility(facility, yesterday);
        }

        log.info("통계 생성 완료 - {}개 시설", facilities.size());
    }

    /**
     * 특정 시설의 특정 날짜 통계 생성
     * 이미 통계가 있으면 업데이트, 없으면 새로 생성
     */
    @Transactional
    public void generateStatisticsForFacility(Facility facility, LocalDate date) {
        // 총 예약 건수
        long total = reservationRepository.countByFacilityAndDateAndStatus(facility.getId(), date, "PENDING")
                   + reservationRepository.countByFacilityAndDateAndStatus(facility.getId(), date, "CONFIRMED")
                   + reservationRepository.countByFacilityAndDateAndStatus(facility.getId(), date, "CANCELED");

        // 승인된 예약 수
        long confirmed = reservationRepository.countByFacilityAndDateAndStatus(facility.getId(), date, "CONFIRMED");

        // 취소된 예약 수
        long canceled = reservationRepository.countByFacilityAndDateAndStatus(facility.getId(), date, "CANCELED");

        // 가동률 계산 (하루 10타임 기준)
        int totalSlots = 10;
        double utilizationRate = (double) confirmed / totalSlots * 100;

        // 이미 존재하면 업데이트, 없으면 새로 생성
        Optional<UsageStatistics> existing =
                statisticsRepository.findByFacilityIdAndStatisticsDate(facility.getId(), date);

        UsageStatistics statistics = existing.orElse(
                UsageStatistics.builder()
                        .facility(facility)
                        .statisticsDate(date)
                        .build()
        );

        statistics.setTotalReservations((int) total);
        statistics.setConfirmedReservations((int) confirmed);
        statistics.setCanceledReservations((int) canceled);
        statistics.setUtilizationRate(Math.min(utilizationRate, 100.0)); // 최대 100%

        statisticsRepository.save(statistics);
    }

    /**
     * 특정 시설의 기간별 통계 조회 (관리자 대시보드)
     */
    @Transactional(readOnly = true)
    public List<UsageStatistics> getStatistics(Long facilityId, LocalDate startDate, LocalDate endDate) {
        return statisticsRepository.findByFacilityIdAndStatisticsDateBetween(facilityId, startDate, endDate);
    }

    /**
     * 오늘 날짜 전체 시설 통계 (대시보드 요약)
     */
    @Transactional(readOnly = true)
    public List<UsageStatistics> getTodayStatistics() {
        return statisticsRepository.findByStatisticsDate(LocalDate.now().minusDays(1));
    }
}
