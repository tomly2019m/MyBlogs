package com.blog.controller.admin;

import com.blog.entity.Comment;
import com.blog.service.CommentService;
import com.blog.vo.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    @GetMapping
    public ApiResponse<Page<Comment>> getAllComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.success(commentService.getAllComments(pageable));
    }

    @GetMapping("/pending")
    public ApiResponse<Page<Comment>> getPendingComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.success(commentService.getPendingComments(pageable));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<Void> approveComment(@PathVariable String id) {
        commentService.approveComment(id);
        return ApiResponse.success("审核通过", null);
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<Void> rejectComment(@PathVariable String id) {
        commentService.rejectComment(id);
        return ApiResponse.success("已拒绝", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable String id) {
        commentService.deleteComment(id);
        return ApiResponse.success("删除成功", null);
    }
}
