package com.blog.service;

import com.blog.dto.ArticleRequest;
import com.blog.entity.Article;
import com.blog.vo.ArticleVO;
import com.blog.vo.PageVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ArticleService {

    ArticleVO createArticle(ArticleRequest request);

    ArticleVO updateArticle(String id, ArticleRequest request);

    void deleteArticle(String id);

    ArticleVO getArticleById(String id);

    ArticleVO getArticleBySlug(String slug);

    PageVO<ArticleVO> getPublishedArticles(Pageable pageable);

    PageVO<ArticleVO> getArticlesByCategory(String categoryId, Pageable pageable);

    PageVO<ArticleVO> getArticlesByTag(String tag, Pageable pageable);

    Page<ArticleVO> searchArticles(String keyword, Pageable pageable);

    Page<ArticleVO> getAllArticles(Pageable pageable);

    List<String> getAllTags();

    Map<String, List<ArticleVO>> getArchives();

    void incrementViewCount(String id);

    ArticleVO toVO(Article article);
}
