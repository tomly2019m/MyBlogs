package com.blog.controller;

import com.blog.service.SiteConfigService;
import com.blog.vo.ApiResponse;
import com.blog.vo.SiteConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site-config")
@RequiredArgsConstructor
public class SiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    public ApiResponse<SiteConfigVO> getSiteConfig() {
        return ApiResponse.success(siteConfigService.getSiteConfig());
    }
}
