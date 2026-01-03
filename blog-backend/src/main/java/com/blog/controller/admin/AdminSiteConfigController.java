package com.blog.controller.admin;

import com.blog.dto.SiteConfigRequest;
import com.blog.service.SiteConfigService;
import com.blog.vo.ApiResponse;
import com.blog.vo.SiteConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/site-config")
@RequiredArgsConstructor
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    public ApiResponse<SiteConfigVO> getSiteConfig() {
        return ApiResponse.success(siteConfigService.getSiteConfig());
    }

    @PutMapping
    public ApiResponse<SiteConfigVO> updateSiteConfig(@RequestBody SiteConfigRequest request) {
        return ApiResponse.success(siteConfigService.updateSiteConfig(request));
    }
}
