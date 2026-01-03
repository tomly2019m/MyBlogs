package com.blog.repository;

import com.blog.entity.SiteConfig;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SiteConfigRepository extends MongoRepository<SiteConfig, String> {

    Optional<SiteConfig> findByKey(String key);
}
