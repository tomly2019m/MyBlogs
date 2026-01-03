package com.blog.dto;

import lombok.Data;

@Data
public class SiteConfigRequest {
    private String siteTitle;
    private String siteSubtitle;
    private String siteDescription;
    private String authorName;
    private String authorEmail;
    private String github;
}
