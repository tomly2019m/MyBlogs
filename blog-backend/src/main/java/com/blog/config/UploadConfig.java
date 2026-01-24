package com.blog.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
@Data
@ConfigurationProperties(prefix = "upload")
public class UploadConfig {
    private String path = "uploads/images";
    private List<String> allowedTypes = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    private long maxSize = 10 * 1024 * 1024; // 10MB
}
