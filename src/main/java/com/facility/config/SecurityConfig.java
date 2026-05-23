package com.facility.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 보안 설정 클래스
 *
 * 주요 설정:
 * - URL별 접근 권한 설정 (일반사용자 vs 관리자)
 * - 로그인/로그아웃 처리
 * - 비밀번호 암호화 방식 설정 (BCrypt)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // @PreAuthorize 사용 가능하게 활성화
public class SecurityConfig {

    /**
     * 비밀번호 암호화 방식: BCrypt
     * BCrypt는 단방향 해시 함수 - 암호화는 되지만 복호화는 불가
     * 같은 비밀번호도 매번 다른 해시값 생성 (솔트 자동 적용)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * HTTP 보안 설정
     * URL별로 어떤 권한이 필요한지 정의
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            // URL별 접근 권한 설정
            .authorizeHttpRequests(auth -> auth
                // 누구나 접근 가능 (로그인 불필요)
                .requestMatchers("/", "/login", "/signup", "/facilities", "/facilities/**").permitAll()
                .requestMatchers("/api/auth/**", "/api/facilities", "/api/facilities/**").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()

                // 관리자만 접근 가능
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")

                // 나머지는 로그인 필요
                .anyRequest().authenticated()
            )

            // 로그인 설정
            .formLogin(form -> form
                .loginPage("/login")                    // 커스텀 로그인 페이지
                .loginProcessingUrl("/api/auth/login")  // 로그인 처리 URL
                .defaultSuccessUrl("/", true)           // 로그인 성공 시 이동
                .failureUrl("/login?error=true")        // 로그인 실패 시 이동
                .permitAll()
            )

            // 로그아웃 설정
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)    // 세션 무효화
                .deleteCookies("JSESSIONID")    // 쿠키 삭제
                .permitAll()
            );

        return http.build();
    }
}
