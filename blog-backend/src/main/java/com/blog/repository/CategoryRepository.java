package com.blog.repository;

import com.blog.entity.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {

    Optional<Category> findBySlug(String slug);

    List<Category> findAllByOrderByOrderAsc();

    boolean existsBySlug(String slug);
}
