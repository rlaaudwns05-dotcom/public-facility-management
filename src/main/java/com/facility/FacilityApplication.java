package com.facility;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 스마트 공공시설 통합 관리 시스템 - 메인 실행 클래스
 *
 * @SpringBootApplication : 스프링부트 자동 설정 + 컴포넌트 스캔 활성화
 * @EnableScheduling      : @Scheduled 어노테이션으로 스케줄러 사용 가능하게 활성화
 */
@SpringBootApplication
@EnableScheduling
public class FacilityApplication {

    public static void main(String[] args) {
        SpringApplication.run(FacilityApplication.class, args);
        System.out.println("===================================");
        System.out.println(" 공공시설 통합 관리 시스템 시작!");
        System.out.println(" http://localhost:8081 접속");
        System.out.println("===================================");
    }
}
