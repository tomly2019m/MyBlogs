package com.blog.repository;

import com.blog.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends MongoRepository<Article, String> {

    Optional<Article> findBySlug(String slug);

    Page<Article> findByStatus(Article.ArticleStatus status, Pageable pageable);

    Page<Article> findByStatusAndCategoryId(Article.ArticleStatus status, String categoryId, Pageable pageable);

    Page<Article> findByStatusAndTagsContaining(Article.ArticleStatus status, String tag, Pageable pageable);

    @Query("{ 'status': 'PUBLISHED', '$or': [ { 'title': { '$regex': ?0, '$options': 'i' } }, { 'content': { '$regex': ?0, '$options': 'i' } }, { 'summary': { '$regex': ?0, '$options': 'i' } } ] }")
    Page<Article> searchByKeyword(String keyword, Pageable pageable);

    @Query("{ '$or': [ { 'title': { '$regex': ?0, '$options': 'i' } }, { 'content': { '$regex': ?0, '$options': 'i' } }, { 'summary': { '$regex': ?0, '$options': 'i' } }, { 'tags': { '$regex': ?0, '$options': 'i' } } ] }")
    Page<Article> searchAllByKeyword(String keyword, Pageable pageable);

    List<Article> findByStatusOrderByIsTopDescPublishedAtDesc(Article.ArticleStatus status);

    long countByStatus(Article.ArticleStatus status);

    long countByCategoryId(String categoryId);

    boolean existsBySlug(String slug);
}
