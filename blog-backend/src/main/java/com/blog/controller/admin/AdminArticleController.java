package com.blog.controller.admin;

import com.blog.dto.ArticleRequest;
import com.blog.dto.ExportRequest;
import com.blog.repository.ArticleRepository;
import com.blog.service.ArticleExportService;
import com.blog.service.ArticleService;
import com.blog.vo.ApiResponse;
import com.blog.vo.ArticleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;
    private final ArticleExportService articleExportService;
    private final ArticleRepository articleRepository;

    @GetMapping
    public ApiResponse<Page<ArticleVO>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        if (StringUtils.hasText(keyword)) {
            // 有搜索关键字时执行搜索
            Page<ArticleVO> result = articleRepository.searchAllByKeyword(keyword, pageable)
                    .map(articleService::toVO);
            return ApiResponse.success(result);
        }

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

    /**
     * 导出单篇文章为 Markdown 文件
     */
    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportArticle(@PathVariable String id) {
        String content = articleExportService.exportArticleAsMarkdown(id);
        String fileName = articleExportService.getExportFileName(id) + ".md";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodeFileName(fileName))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 批量导出文章为 ZIP 压缩包
     */
    @PostMapping("/export-batch")
    public ResponseEntity<byte[]> exportArticlesBatch(@Valid @RequestBody ExportRequest request) {
        byte[] zipContent = articleExportService.exportArticlesAsZip(request.getIds());

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "articles-export-" + timestamp + ".zip";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodeFileName(fileName))
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(zipContent);
    }

    /**
     * URL 编码文件名（支持中文）
     */
    private String encodeFileName(String fileName) {
        return URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
