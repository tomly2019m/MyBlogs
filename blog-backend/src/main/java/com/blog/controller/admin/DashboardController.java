package com.blog.controller.admin;

import com.blog.service.DashboardService;
import com.blog.vo.ApiResponse;
import com.blog.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardVO> getDashboard() {
        return ApiResponse.success(dashboardService.getDashboardData());
    }
}
