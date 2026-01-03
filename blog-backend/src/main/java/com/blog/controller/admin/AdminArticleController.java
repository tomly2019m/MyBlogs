package com.blog.controller.admin;

import com.blog.dto.ArticleRequest;
import com.blog.service.ArticleService;
import com.blog.vo.ApiResponse;
import com.blog.vo.ArticleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;

    @GetMapping
    public ApiResponse<Page<ArticleVO>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.success(articleService.getAllArticles(pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<ArticleVO> getArticle(@PathVariable String id) {
        return ApiResponse.success(articleService.getArticleById(id));
    }

    @PostMapping
    public ApiResponse<ArticleVO> createArticle(@Valid @RequestBody ArticleRequest request) {
        return ApiResponse.success(articleService.createArticle(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ArticleVO> updateArticle(@PathVariable String id,
                                                 @Valid @RequestBody ArticleRequest request) {
        return ApiResponse.success(articleService.updateArticle(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteArticle(@PathVariable String id) {
        articleService.deleteArticle(id);
        return ApiResponse.success("删除成功", null);
    }
}
