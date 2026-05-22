package com.facility.controller;

import com.facility.service.FacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 화면 컨트롤러 - HTML 페이지 반환
 *
 * @Controller: HTML 템플릿(Thymeleaf)을 반환
 * @RestController와 다르게 JSON이 아닌 HTML 뷰를 반환
 *
 * Model: Thymeleaf 템플릿에 데이터를 전달하는 객체
 */
@Controller
@RequiredArgsConstructor
public class ViewController {

    private final FacilityService facilityService;

    /**
     * 메인 페이지
     * GET /
     * → templates/index.html 반환
     */
    @GetMapping("/")
    public String index(Model model) {
        // 인기 시설 TOP5를 화면에 전달
        model.addAttribute("popularFacilities", facilityService.getPopularFacilities());
        return "index"; // templates/index.html
    }

    /**
     * 로그인 페이지
     * GET /login
     */
    @GetMapping("/login")
    public String login() {
        return "login"; // templates/login.html
    }

    /**
     * 회원가입 페이지
     * GET /signup
     */
    @GetMapping("/signup")
    public String signup() {
        return "signup"; // templates/signup.html
    }

    /**
     * 시설 목록 페이지
     * GET /facilities
     */
    @GetMapping("/facilities")
    public String facilities(Model model) {
        model.addAttribute("facilities", facilityService.getFacilities(0, 10));
        return "facilities"; // templates/facilities.html
    }

    /**
     * 시설 상세 페이지
     * GET /facilities/{id}
     */
    @GetMapping("/facilities/{id}")
    public String facilityDetail(@PathVariable Long id, Model model) {
        model.addAttribute("facility", facilityService.getFacility(id));
        return "facility-detail"; // templates/facility-detail.html
    }

    /**
     * 관리자 대시보드 페이지
     * GET /admin
     */
    @GetMapping("/admin")
    public String adminDashboard() {
        return "admin"; // templates/admin.html
    }
}
