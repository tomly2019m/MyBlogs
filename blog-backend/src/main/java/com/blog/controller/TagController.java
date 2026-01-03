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

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final ArticleService articleService;

    @GetMapping
    public ApiResponse<List<String>> getAllTags() {
        return ApiResponse.success(articleService.getAllTags());
    }

    @GetMapping("/{tag}/articles")
    public ApiResponse<PageVO<ArticleVO>> getArticlesByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishedAt"));
        return ApiResponse.success(articleService.getArticlesByTag(tag, pageable));
    }
}
