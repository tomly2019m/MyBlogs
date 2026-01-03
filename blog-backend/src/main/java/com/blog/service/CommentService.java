package com.blog.service;

import com.blog.dto.CommentRequest;
import com.blog.entity.Comment;
import com.blog.vo.CommentVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CommentService {

    CommentVO createComment(CommentRequest request, String ip, String userAgent);

    void deleteComment(String id);

    void approveComment(String id);

    void rejectComment(String id);

    List<CommentVO> getApprovedCommentsByArticle(String articleId);

    Page<Comment> getAllComments(Pageable pageable);

    Page<Comment> getPendingComments(Pageable pageable);
}
