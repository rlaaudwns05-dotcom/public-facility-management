package com.facility.service;

import com.facility.domain.PublicData;
import com.facility.repository.PublicDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 공공데이터 수집 서비스
 *
 * data.go.kr에서 API 키로 데이터를 가져와서 DB에 저장하는 핵심 로직
 * 스케줄러(DataCollectionScheduler)에서 이 메서드들을 주기적으로 호출함
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PublicDataService {

    private final PublicDataRepository publicDataRepository;

    // WebClient: Spring에서 HTTP 요청을 보내는 도구
    // data.go.kr API 서버에 GET 요청을 보낼 때 사용
    private final WebClient webClient = WebClient.create();

    // application.yml에 설정한 API 키를 자동으로 주입
    @Value("${public.api.key}")
    private String apiKey;

    // =============================================
    // 1. 도서관 데이터 수집
    // =============================================

    /**
     * data.go.kr 도서관 API 호출 → JSON 응답 → DB 저장
     */
    @Transactional
    public void collectLibraryData() {
        log.info("도서관 데이터 수집 시작");
        try {
            // API URL 조합 (디코딩키 + 파라미터)
            String url = "http://data4library.kr/api/libSrch"
                    + "?authKey=" + apiKey    // 발급받은 디코딩키
                    + "&pageNo=1"
                    + "&pageSize=100"
                    + "&format=json";

            // WebClient로 GET 요청 → 응답을 문자열로 받기
            // .block(): 비동기 요청이지만 응답 올 때까지 기다림
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 원본 JSON을 먼저 DB에 저장 (파싱 실패해도 데이터 보존)
            saveRawData("LIBRARY", response);

            // JSON 파싱해서 각 도서관 정보 추출 후 저장
            parseLibraryData(response);

            log.info("도서관 데이터 수집 완료");
        } catch (Exception e) {
            log.error("도서관 데이터 수집 실패: {}", e.getMessage());
        }
    }

    // =============================================
    // 2. 체육시설 데이터 수집
    // =============================================

    /**
     * data.go.kr 공공체육시설 API 호출 → JSON 응답 → DB 저장
     */
    @Transactional
    public void collectSportsData() {
        log.info("체육시설 데이터 수집 시작");
        try {
            String url = "https://apis.data.go.kr/B551014/SRVC_OUTDOR_SPRTS_FCLTY_INFO/getUdtrSrvcSportsFcltyInfo"
                    + "?serviceKey=" + apiKey
                    + "&pageNo=1"
                    + "&numOfRows=100"
                    + "&type=json";

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            saveRawData("SPORTS", response);
            parseSportsData(response);

            log.info("체육시설 데이터 수집 완료");
        } catch (Exception e) {
            log.error("체육시설 데이터 수집 실패: {}", e.getMessage());
        }
    }

    // =============================================
    // 3. 원본 JSON 저장 (파싱 전 보관용)
    // =============================================

    /**
     * API 응답 원본 JSON을 DB에 먼저 저장
     * 파싱 실패해도 원본이 남아있어 나중에 재처리 가능
     */
    private void saveRawData(String dataType, String rawJson) {
        PublicData rawData = PublicData.builder()
                .dataType(dataType)
                .rawData(rawJson)
                .parsed(false)              // 아직 파싱 안 됨
                .collectedAt(LocalDateTime.now())
                .build();

        publicDataRepository.save(rawData);
        log.info("원본 데이터 저장 완료 - 타입: {}", dataType);
    }

    // =============================================
    // 4. 도서관 JSON 파싱
    // =============================================

    /**
     * 도서관 API 응답 JSON 파싱
     * JSON 구조: response → libs → lib[] → {libName, address, tel}
     */
    private void parseLibraryData(String jsonStr) {
        try {
            JSONObject root = new JSONObject(jsonStr);
            JSONObject response = root.getJSONObject("response");
            JSONArray libs = response.getJSONObject("libs").getJSONArray("lib");

            for (int i = 0; i < libs.length(); i++) {
                JSONObject lib = libs.getJSONObject(i);

                PublicData data = PublicData.builder()
                        .dataType("LIBRARY")
                        .facilityName(getJsonString(lib, "libName"))  // 도서관명
                        .address(getJsonString(lib, "address"))        // 주소
                        .contact(getJsonString(lib, "tel"))            // 전화번호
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
    // 5. 체육시설 JSON 파싱
    // =============================================

    /**
     * 체육시설 API 응답 JSON 파싱
     * JSON 구조: response → body → items → item[] → {fcltyNm, roadAddr, telNo}
     */
    private void parseSportsData(String jsonStr) {
        try {
            JSONObject root = new JSONObject(jsonStr);
            JSONArray items = root
                    .getJSONObject("response")
                    .getJSONObject("body")
                    .getJSONObject("items")
                    .getJSONArray("item");

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);

                PublicData data = PublicData.builder()
                        .dataType("SPORTS")
                        .facilityName(getJsonString(item, "fcltyNm"))  // 시설명
                        .address(getJsonString(item, "roadAddr"))       // 도로명주소
                        .contact(getJsonString(item, "telNo"))          // 전화번호
                        .rawData(item.toString())
                        .parsed(true)
                        .collectedAt(LocalDateTime.now())
                        .build();

                publicDataRepository.save(data);
            }

            log.info("체육시설 {}개 파싱 완료", items.length());
        } catch (Exception e) {
            log.error("체육시설 데이터 파싱 실패: {}", e.getMessage());
        }
    }

    // =============================================
    // 6. 파싱 실패 데이터 재처리
    // =============================================

    /**
     * 파싱 실패한 데이터를 다시 처리 (스케줄러에서 매일 새벽 3시 호출)
     */
    @Transactional
    public void retryFailedData() {
        List<PublicData> failedList = publicDataRepository.findByParsedFalse();
        log.info("재처리 대상: {}건", failedList.size());

        for (PublicData data : failedList) {
            try {
                if ("LIBRARY".equals(data.getDataType())) {
                    parseLibraryData(data.getRawData());
                } else if ("SPORTS".equals(data.getDataType())) {
                    parseSportsData(data.getRawData());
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
    // 7. JSON 안전하게 값 꺼내기 (null 방지)
    // =============================================

    /**
     * JSON 객체에서 특정 키의 값을 안전하게 꺼냄
     * 키가 없거나 null이면 null 반환 (NullPointerException 방지)
     */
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
