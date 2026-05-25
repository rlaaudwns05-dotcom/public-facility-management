package com.facility.service;

import com.facility.domain.Facility;
import com.facility.domain.PublicData;
import com.facility.repository.FacilityRepository;
import com.facility.repository.PublicDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 공공데이터 수집 서비스
 *
 * [도서관] data4library.kr API 호출 방식 (실시간 수집)
 * [체육시설] 충청북도 공공체육시설 현황 CSV 파일 파싱 방식
 *   - 출처: 공공데이터포털 (충청북도_공공체육시설_현황)
 *   - 전환 사유: 국민체육진흥공단 오픈API 명세 불명확 및 엔드포인트 오류
 *   - API 정상화 시 collectSportsData()만 교체하면 되도록 구조 유지
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicDataService {

    private final PublicDataRepository publicDataRepository;
    private final FacilityRepository facilityRepository;

    private final WebClient webClient = WebClient.create();

    @Value("${public.api.key}")
    private String apiKey;

    // =============================================
    // 1. 도서관 데이터 수집 (API 방식 - 변경 없음)
    // =============================================

    @Transactional
    public void collectLibraryData() {
        log.info("도서관 데이터 수집 시작");
        try {
            String url = "http://data4library.kr/api/libSrch"
                    + "?authKey=" + apiKey
                    + "&pageNo=1"
                    + "&pageSize=100"
                    + "&format=json";

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            saveRawData("LIBRARY", response);
            parseLibraryData(response);

            log.info("도서관 데이터 수집 완료");
        } catch (Exception e) {
            log.error("도서관 데이터 수집 실패: {}", e.getMessage());
        }
    }

    // =============================================
    // 2. 체육시설 데이터 수집 (CSV 파일 파싱 방식)
    // =============================================

    /**
     * 충청북도 공공체육시설 현황 CSV 파일을 읽어서
     * PublicData(원본) + Facility(시설) 테이블에 동시 저장
     *
     * CSV 컬럼: 시설명, 소재지, 소재지도로명주소, 소재지지번주소,
     *           면적(제곱미터), 규격, 수용인원(명), 준공년도, 관리기관, 전화번호
     *
     * 파일 위치: src/main/resources/data/sports_facilities.csv
     */
    @Transactional
    public void collectSportsData() {
        log.info("체육시설 데이터 수집 시작 (CSV 파싱 방식)");
        try {
            ClassPathResource resource = new ClassPathResource("data/sports_facilities.csv");
            InputStream inputStream = resource.getInputStream();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, Charset.forName("EUC-KR")));

            String headerLine = reader.readLine(); // 헤더 스킵
            if (headerLine == null) {
                log.warn("CSV 파일이 비어있습니다.");
                return;
            }

            String line;
            int successCount = 0;
            int skipCount = 0;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                try {
                    String[] cols = line.split(",", -1);
                    if (cols.length < 10) { skipCount++; continue; }

                    String facilityName = cols[0].trim();
                    String region       = cols[1].trim();
                    String roadAddress  = cols[2].trim();
                    String jibunAddress = cols[3].trim();
                    String capacityStr  = cols[6].trim();
                    String contact      = cols[9].trim();

                    if (facilityName.isEmpty()) { skipCount++; continue; }

                    // 주소: 도로명 우선, 없으면 지번, 없으면 시군명으로 대체
                    String address = !roadAddress.isEmpty() ? roadAddress
                                   : !jibunAddress.isEmpty() ? jibunAddress
                                   : "충청북도 " + region;

                    // 수용인원 파싱
                    Integer capacity = null;
                    try {
                        if (!capacityStr.isEmpty()) {
                            capacity = (int) Double.parseDouble(capacityStr);
                        }
                    } catch (NumberFormatException ignored) {}

                    // PublicData 원본 저장
                    PublicData publicData = PublicData.builder()
                            .dataType("SPORTS")
                            .facilityName(facilityName)
                            .address(address)
                            .contact(contact.isEmpty() ? null : contact)
                            .rawData(line)
                            .parsed(true)
                            .collectedAt(LocalDateTime.now())
                            .build();
                    PublicData savedPublicData = publicDataRepository.save(publicData);

                    // Facility 테이블 저장 (중복 방지)
                    boolean exists = facilityRepository
                            .searchWithFilters(null, null, facilityName,
                                    org.springframework.data.domain.PageRequest.of(0, 1))
                            .hasContent();

                    if (!exists) {
                        Facility facility = Facility.builder()
                                .name(facilityName)
                                .type("SPORTS_CENTER")
                                .address(address)
                                .capacity(capacity)
                                .contact(contact.isEmpty() ? null : contact)
                                .status("AVAILABLE")
                                .publicDataId(savedPublicData.getId())
                                .build();
                        facilityRepository.save(facility);
                    }

                    successCount++;
                } catch (Exception e) {
                    log.warn("행 파싱 실패: {}", e.getMessage());
                    skipCount++;
                }
            }

            reader.close();
            log.info("체육시설 데이터 수집 완료 - 성공: {}건, 스킵: {}건", successCount, skipCount);

        } catch (Exception e) {
            log.error("체육시설 데이터 수집 실패: {}", e.getMessage());
        }
    }

    // =============================================
    // 3. 원본 JSON 저장 (도서관용)
    // =============================================

    private void saveRawData(String dataType, String rawJson) {
        PublicData rawData = PublicData.builder()
                .dataType(dataType)
                .rawData(rawJson)
                .parsed(false)
                .collectedAt(LocalDateTime.now())
                .build();
        publicDataRepository.save(rawData);
        log.info("원본 데이터 저장 완료 - 타입: {}", dataType);
    }

    // =============================================
    // 4. 도서관 JSON 파싱 (변경 없음)
    // =============================================

    private void parseLibraryData(String jsonStr) {
        try {
            JSONObject root = new JSONObject(jsonStr);
            JSONObject response = root.getJSONObject("response");
            JSONArray libs = response.getJSONObject("libs").getJSONArray("lib");

            for (int i = 0; i < libs.length(); i++) {
                JSONObject lib = libs.getJSONObject(i);

                PublicData data = PublicData.builder()
                        .dataType("LIBRARY")
                        .facilityName(getJsonString(lib, "libName"))
                        .address(getJsonString(lib, "address"))
                        .contact(getJsonString(lib, "tel"))
                        .rawData(lib.toString())
                        .parsed(true)
                        .collectedAt(LocalDateTime.now())
                        .build();

                publicDataRepository.save(data);
            }
            log.info("도서관 {}개 파싱 완료", libs.length());
        } catch (Exception e) {
            log.error("도서관 데이터 파싱 실패: {}", e.getMessage());
        }
    }

    // =============================================
    // 5. 파싱 실패 데이터 재처리
    // =============================================

    @Transactional
    public void retryFailedData() {
        List<PublicData> failedList = publicDataRepository.findByParsedFalse();
        log.info("재처리 대상: {}건", failedList.size());

        for (PublicData data : failedList) {
            try {
                if ("LIBRARY".equals(data.getDataType())) {
                    parseLibraryData(data.getRawData());
                }
                data.markAsParsed();
                publicDataRepository.save(data);
            } catch (Exception e) {
                data.markAsParsingFailed(e.getMessage());
                publicDataRepository.save(data);
                log.error("재처리 실패 - ID: {}", data.getId());
            }
        }
    }

    // =============================================
    // 6. JSON 안전하게 값 꺼내기
    // =============================================

    private String getJsonString(JSONObject obj, String key) {
        try {
            if (obj.has(key) && !obj.isNull(key)) {
                return obj.getString(key);
            }
        } catch (Exception e) {
            log.warn("JSON 필드 추출 실패 - key: {}", key);
        }
        return null;
    }
}

