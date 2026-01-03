package com.blog.controller;

import com.blog.dto.CommentRequest;
import com.blog.service.CommentService;
import com.blog.vo.ApiResponse;
import com.blog.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{articleId}")
    public ApiResponse<List<CommentVO>> getCommentsByArticle(@PathVariable String articleId) {
        return ApiResponse.success(commentService.getApprovedCommentsByArticle(articleId));
    }

    @PostMapping
    public ApiResponse<CommentVO> createComment(@Valid @RequestBody CommentRequest request,
                                                 HttpServletRequest httpRequest) {
        String ip = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        CommentVO comment = commentService.createComment(request, ip, userAgent);
        return ApiResponse.success("评论已提交，等待审核", comment);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // Get first IP if multiple
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
