package com.blog.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "site_config")
public class SiteConfig {

    @Id
    private String id;

    @Indexed(unique = true)
    private String key;

    private String value;

    private String description;
}
