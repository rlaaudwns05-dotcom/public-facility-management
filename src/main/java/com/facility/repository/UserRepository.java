package com.facility.repository;

import com.facility.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 사용자 Repository - DB 접근 계층
 * JpaRepository 상속만 해도 기본 CRUD 메서드 자동 제공
 */
public interface UserRepository extends JpaRepository<User, Long> {

    // 로그인 시 아이디로 사용자 찾기
    Optional<User> findByUsername(String username);

    // 아이디 중복 체크
    boolean existsByUsername(String username);

    // 이메일 중복 체크
    boolean existsByEmail(String email);

    // 이메일로 사용자 찾기 (비밀번호 찾기 등)
    Optional<User> findByEmail(String email);
}
