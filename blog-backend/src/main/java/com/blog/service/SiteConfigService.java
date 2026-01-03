package com.blog.service;

import com.blog.dto.SiteConfigRequest;
import com.blog.vo.SiteConfigVO;

public interface SiteConfigService {

    SiteConfigVO getSiteConfig();

    SiteConfigVO updateSiteConfig(SiteConfigRequest request);
}
