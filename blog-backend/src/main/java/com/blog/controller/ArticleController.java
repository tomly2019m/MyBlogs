package com.blog.controller;

import com.blog.service.ArticleService;
import com.blog.vo.ApiResponse;
import com.blog.vo.ArticleVO;
import com.blog.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public ApiResponse<PageVO<ArticleVO>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("isTop"), Sort.Order.desc("publishedAt")));
        return ApiResponse.success(articleService.getPublishedArticles(pageable));
    }

    @GetMapping("/{slug}")
    public ApiResponse<ArticleVO> getArticleBySlug(@PathVariable String slug) {
        ArticleVO article = articleService.getArticleBySlug(slug);
        articleService.incrementViewCount(article.getId());
        return ApiResponse.success(article);
    }
}
