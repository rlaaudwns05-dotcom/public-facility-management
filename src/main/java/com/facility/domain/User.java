package com.facility.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * 사용자 엔티티 - users 테이블과 매핑
 *
 * @Entity  : JPA가 이 클래스를 DB 테이블로 관리
 * @Table   : 매핑할 테이블 이름 지정
 * @Getter/@Setter : Lombok이 getter/setter 자동 생성
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username; // 로그인 아이디 (중복 불가)

    @Column(nullable = false)
    private String password; // BCrypt로 암호화된 비밀번호

    @Column(unique = true, nullable = false, length = 100)
    private String email; // 이메일 (중복 불가)

    @Column(nullable = false, length = 20)
    private String name; // 실명

    @Column(length = 20)
    private String phone; // 전화번호

    // 권한: ROLE_USER (일반사용자), ROLE_ADMIN (관리자)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String role = "ROLE_USER"; // 기본값: 일반사용자

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true; // 계정 활성화 여부

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // DB 저장 전 자동 실행 - 생성 시간 설정
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // DB 수정 전 자동 실행 - 수정 시간 갱신
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
