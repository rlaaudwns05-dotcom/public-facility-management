package com.facility.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO (Data Transfer Object) - 클라이언트와 서버 간 데이터 전달용 객체
 *
 * 엔티티(Entity)를 직접 외부에 노출하지 않고
 * 필요한 필드만 담아서 주고받기 위해 사용
 */

// =============================================
// 1. 회원가입 요청 DTO
// =============================================
class SignupRequestInner {
    @NotBlank(message = "아이디를 입력해주세요")
    @Size(min = 4, max = 20, message = "아이디는 4-20자 사이여야 합니다")
    private String username;

    @NotBlank(message = "비밀번호를 입력해주세요")
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다")
    private String password;

    @NotBlank(message = "이메일을 입력해주세요")
    @Email(message = "올바른 이메일 형식이 아닙니다")
    private String email;

    @NotBlank(message = "이름을 입력해주세요")
    private String name;

    private String phone;
}

// =============================================
// 2. 시설 생성/수정 요청 DTO
// =============================================
class FacilityRequestInner {
    @NotBlank(message = "시설명을 입력해주세요")
    private String name;

    @NotBlank(message = "시설 종류를 선택해주세요")
    private String type; // LIBRARY, SPORTS_CENTER, PARKING

    private String address;
    private Integer capacity;
    private String operatingHours;
    private String contact;
    private String status;
}

// =============================================
// 3. 예약 생성 요청 DTO
// =============================================
class ReservationRequestInner {
    @NotNull(message = "시설을 선택해주세요")
    private Long facilityId;

    @NotNull(message = "날짜를 선택해주세요")
    private LocalDate reservationDate;

    @NotNull(message = "시작 시간을 선택해주세요")
    private LocalTime startTime;

    @NotNull(message = "종료 시간을 선택해주세요")
    private LocalTime endTime;

    @Min(value = 1, message = "최소 1명 이상이어야 합니다")
    private Integer numberOfPeople;

    private String purpose;
}
