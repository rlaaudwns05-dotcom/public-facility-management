package com.facility.service;

import com.facility.domain.User;
import com.facility.dto.SignupRequest;
import com.facility.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;

/**
 * 사용자 서비스 - 회원가입, 로그인, 인증 처리
 *
 * UserDetailsService 구현 → Spring Security가 로그인 시 이 메서드로 사용자 조회
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Spring Security 로그인 처리 메서드
     * 로그인 시 아이디로 사용자 조회 → 없으면 예외 발생
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

        // Spring Security UserDetails 객체로 변환
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))
        );
    }

    /**
     * 회원가입 처리
     * 1. 아이디/이메일 중복 체크
     * 2. 비밀번호 BCrypt 암호화
     * 3. DB 저장
     */
    @Transactional
    public User signup(SignupRequest request) {
        // 아이디 중복 체크
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        // 이메일 중복 체크
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        // 비밀번호 BCrypt 암호화 후 저장
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword())) // 암호화!
                .email(request.getEmail())
                .name(request.getName())
                .phone(request.getPhone())
                .role("ROLE_USER")
                .build();

        User savedUser = userRepository.save(user);
        log.info("회원가입 완료 - 아이디: {}", savedUser.getUsername());
        return savedUser;
    }

    // 아이디 중복 체크 (Ajax 호출용)
    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    // 이메일 중복 체크 (Ajax 호출용)
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    // 사용자 정보 조회
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }
}
