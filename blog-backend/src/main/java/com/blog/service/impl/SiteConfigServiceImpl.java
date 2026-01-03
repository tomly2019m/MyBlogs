package com.blog.service.impl;

import com.blog.dto.SiteConfigRequest;
import com.blog.entity.SiteConfig;
import com.blog.repository.SiteConfigRepository;
import com.blog.service.SiteConfigService;
import com.blog.vo.SiteConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SiteConfigServiceImpl implements SiteConfigService {

    private final SiteConfigRepository siteConfigRepository;

    private static final String KEY_SITE_TITLE = "siteTitle";
    private static final String KEY_SITE_SUBTITLE = "siteSubtitle";
    private static final String KEY_SITE_DESCRIPTION = "siteDescription";
    private static final String KEY_AUTHOR_NAME = "authorName";
    private static final String KEY_AUTHOR_EMAIL = "authorEmail";
    private static final String KEY_GITHUB = "github";

    @Override
    public SiteConfigVO getSiteConfig() {
        List<SiteConfig> configs = siteConfigRepository.findAll();
        Map<String, String> configMap = new HashMap<>();
        for (SiteConfig config : configs) {
            configMap.put(config.getKey(), config.getValue());
        }

        SiteConfigVO vo = new SiteConfigVO();
        vo.setSiteTitle(configMap.getOrDefault(KEY_SITE_TITLE, "My Blog"));
        vo.setSiteSubtitle(configMap.getOrDefault(KEY_SITE_SUBTITLE, ""));
        vo.setSiteDescription(configMap.getOrDefault(KEY_SITE_DESCRIPTION, ""));
        vo.setAuthorName(configMap.getOrDefault(KEY_AUTHOR_NAME, "Admin"));
        vo.setAuthorEmail(configMap.getOrDefault(KEY_AUTHOR_EMAIL, ""));
        vo.setGithub(configMap.getOrDefault(KEY_GITHUB, ""));

        return vo;
    }

    @Override
    public SiteConfigVO updateSiteConfig(SiteConfigRequest request) {
        saveOrUpdateConfig(KEY_SITE_TITLE, request.getSiteTitle());
        saveOrUpdateConfig(KEY_SITE_SUBTITLE, request.getSiteSubtitle());
        saveOrUpdateConfig(KEY_SITE_DESCRIPTION, request.getSiteDescription());
        saveOrUpdateConfig(KEY_AUTHOR_NAME, request.getAuthorName());
        saveOrUpdateConfig(KEY_AUTHOR_EMAIL, request.getAuthorEmail());
        saveOrUpdateConfig(KEY_GITHUB, request.getGithub());

        return getSiteConfig();
    }

    private void saveOrUpdateConfig(String key, String value) {
        SiteConfig config = siteConfigRepository.findByKey(key)
                .orElseGet(() -> {
                    SiteConfig newConfig = new SiteConfig();
                    newConfig.setKey(key);
                    return newConfig;
                });
        config.setValue(value != null ? value : "");
        siteConfigRepository.save(config);
    }
}
