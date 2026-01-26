package com.blog.service.impl;

import com.blog.config.RedisConfig.CacheNames;
import com.blog.dto.ArticleRequest;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.exception.BusinessException;
import com.blog.repository.ArticleRepository;
import com.blog.repository.CategoryRepository;
import com.blog.service.ArticleService;
import com.blog.vo.ArticleVO;
import com.blog.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Caching(evict = {
            @CacheEvict(value = CacheNames.ARTICLE_LIST, allEntries = true),
            @CacheEvict(value = CacheNames.TAG, allEntries = true),
            @CacheEvict(value = CacheNames.ARCHIVE, allEntries = true),
            @CacheEvict(value = CacheNames.DASHBOARD, allEntries = true)
    })
    public ArticleVO createArticle(ArticleRequest request) {
        Article article = new Article();
        mapRequestToEntity(request, article);

        if (!StringUtils.hasText(article.getSlug())) {
            article.setSlug(generateSlug(request.getTitle()));
        }

        if (articleRepository.existsBySlug(article.getSlug())) {
            article.setSlug(article.getSlug() + "-" + System.currentTimeMillis());
        }

        if ("PUBLISHED".equals(request.getStatus())) {
            article.setPublishedAt(LocalDateTime.now());
        }

        Article saved = articleRepository.save(article);
        return toVO(saved);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = CacheNames.ARTICLE, allEntries = true),
            @CacheEvict(value = CacheNames.ARTICLE_LIST, allEntries = true),
            @CacheEvict(value = CacheNames.TAG, allEntries = true),
            @CacheEvict(value = CacheNames.ARCHIVE, allEntries = true),
            @CacheEvict(value = CacheNames.DASHBOARD, allEntries = true)
    })
    public ArticleVO updateArticle(String id, ArticleRequest request) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));

        boolean wasPublished = article.getStatus() == Article.ArticleStatus.PUBLISHED;
        mapRequestToEntity(request, article);

        if ("PUBLISHED".equals(request.getStatus()) && !wasPublished) {
            article.setPublishedAt(LocalDateTime.now());
        }

        Article saved = articleRepository.save(article);
        return toVO(saved);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = CacheNames.ARTICLE, allEntries = true),
            @CacheEvict(value = CacheNames.ARTICLE_LIST, allEntries = true),
            @CacheEvict(value = CacheNames.TAG, allEntries = true),
            @CacheEvict(value = CacheNames.ARCHIVE, allEntries = true),
            @CacheEvict(value = CacheNames.DASHBOARD, allEntries = true)
    })
    public void deleteArticle(String id) {
        if (!articleRepository.existsById(id)) {
            throw new BusinessException("文章不存在");
        }
        articleRepository.deleteById(id);
    }

    @Override
    @Cacheable(value = CacheNames.ARTICLE, key = "#id")
    public ArticleVO getArticleById(String id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));
        return toVO(article);
    }

    @Override
    @Cacheable(value = CacheNames.ARTICLE, key = "'slug:' + #slug")
    public ArticleVO getArticleBySlug(String slug) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("文章不存在"));
        return toVO(article);
    }

    @Override
    @Cacheable(value = CacheNames.ARTICLE_LIST, key = "'published:' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public PageVO<ArticleVO> getPublishedArticles(Pageable pageable) {
        Page<Article> articles = articleRepository.findByStatus(Article.ArticleStatus.PUBLISHED, pageable);
        return PageVO.from(articles.map(this::toVO));
    }

    @Override
    @Cacheable(value = CacheNames.ARTICLE_LIST, key = "'category:' + #categoryId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public PageVO<ArticleVO> getArticlesByCategory(String categoryId, Pageable pageable) {
        Page<Article> articles = articleRepository.findByStatusAndCategoryId(
                Article.ArticleStatus.PUBLISHED, categoryId, pageable);
        return PageVO.from(articles.map(this::toVO));
    }

    @Override
    @Cacheable(value = CacheNames.ARTICLE_LIST, key = "'tag:' + #tag + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public PageVO<ArticleVO> getArticlesByTag(String tag, Pageable pageable) {
        Page<Article> articles = articleRepository.findByStatusAndTagsContaining(
                Article.ArticleStatus.PUBLISHED, tag, pageable);
        return PageVO.from(articles.map(this::toVO));
    }

    @Override
    public Page<ArticleVO> searchArticles(String keyword, Pageable pageable) {
        Page<Article> articles = articleRepository.searchByKeyword(keyword, pageable);
        return articles.map(this::toVO);
    }

    @Override
    public Page<ArticleVO> getAllArticles(Pageable pageable) {
        Page<Article> articles = articleRepository.findAll(pageable);
        return articles.map(this::toVO);
    }

    @Override
    @Cacheable(value = CacheNames.TAG, key = "'all'")
    public List<String> getAllTags() {
        List<Article> articles = articleRepository.findByStatusOrderByIsTopDescPublishedAtDesc(
                Article.ArticleStatus.PUBLISHED);
        return articles.stream()
                .flatMap(article -> article.getTags().stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = CacheNames.ARCHIVE, key = "'all'")
    public Map<String, List<ArticleVO>> getArchives() {
        List<Article> articles = articleRepository.findByStatusOrderByIsTopDescPublishedAtDesc(
                Article.ArticleStatus.PUBLISHED);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        return articles.stream()
                .filter(a -> a.getPublishedAt() != null)
                .collect(Collectors.groupingBy(
                        article -> article.getPublishedAt().format(formatter),
                        LinkedHashMap::new,
                        Collectors.mapping(this::toVO, Collectors.toList())
                ));
    }

    @Override
    public void incrementViewCount(String id) {
        articleRepository.findById(id).ifPresent(article -> {
            article.setViewCount(article.getViewCount() + 1);
            articleRepository.save(article);
        });
    }

    private void mapRequestToEntity(ArticleRequest request, Article article) {
        article.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getSlug())) {
            article.setSlug(request.getSlug());
        }
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCoverImage(request.getCoverImage());
        article.setCategoryId(request.getCategoryId());
        article.setTags(request.getTags());
        article.setStatus(Article.ArticleStatus.valueOf(request.getStatus()));
        article.setIsTop(request.getIsTop());
    }

    @Override
    public ArticleVO toVO(Article article) {
        String categoryName = null;
        if (StringUtils.hasText(article.getCategoryId())) {
            categoryName = categoryRepository.findById(article.getCategoryId())
                    .map(Category::getName)
                    .orElse(null);
        }

        return ArticleVO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .content(article.getContent())
                .summary(article.getSummary())
                .coverImage(article.getCoverImage())
                .categoryId(article.getCategoryId())
                .categoryName(categoryName)
                .tags(article.getTags())
                .status(article.getStatus().name())
                .viewCount(article.getViewCount())
                .likeCount(article.getLikeCount())
                .isTop(article.getIsTop())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .publishedAt(article.getPublishedAt())
                .build();
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-|-$", "");
    }
}
