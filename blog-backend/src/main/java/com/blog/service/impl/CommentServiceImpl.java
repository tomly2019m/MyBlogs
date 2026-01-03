package com.blog.service.impl;

import com.blog.dto.CommentRequest;
import com.blog.entity.Comment;
import com.blog.exception.BusinessException;
import com.blog.repository.CommentRepository;
import com.blog.service.CommentService;
import com.blog.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    @Override
    public CommentVO createComment(CommentRequest request, String ip, String userAgent) {
        Comment comment = new Comment();
        comment.setArticleId(request.getArticleId());
        comment.setParentId(request.getParentId());
        comment.setNickname(request.getNickname());
        comment.setEmail(request.getEmail());
        comment.setWebsite(request.getWebsite());
        comment.setContent(request.getContent());
        comment.setIp(ip);
        comment.setUserAgent(userAgent);
        comment.setStatus(Comment.CommentStatus.PENDING);

        Comment saved = commentRepository.save(comment);
        return toVO(saved);
    }

    @Override
    public void deleteComment(String id) {
        if (!commentRepository.existsById(id)) {
            throw new BusinessException("评论不存在");
        }
        commentRepository.deleteById(id);
    }

    @Override
    public void approveComment(String id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("评论不存在"));
        comment.setStatus(Comment.CommentStatus.APPROVED);
        commentRepository.save(comment);
    }

    @Override
    public void rejectComment(String id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("评论不存在"));
        comment.setStatus(Comment.CommentStatus.SPAM);
        commentRepository.save(comment);
    }

    @Override
    public List<CommentVO> getApprovedCommentsByArticle(String articleId) {
        List<Comment> comments = commentRepository.findByArticleIdAndStatusOrderByCreatedAtDesc(
                articleId, Comment.CommentStatus.APPROVED);

        // Build tree structure
        Map<String, List<Comment>> childrenMap = comments.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Comment::getParentId));

        return comments.stream()
                .filter(c -> c.getParentId() == null)
                .map(c -> toVOWithReplies(c, childrenMap))
                .collect(Collectors.toList());
    }

    @Override
    public Page<Comment> getAllComments(Pageable pageable) {
        return commentRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    public Page<Comment> getPendingComments(Pageable pageable) {
        return commentRepository.findByStatus(Comment.CommentStatus.PENDING, pageable);
    }

    private CommentVO toVO(Comment comment) {
        return CommentVO.builder()
                .id(comment.getId())
                .articleId(comment.getArticleId())
                .parentId(comment.getParentId())
                .nickname(comment.getNickname())
                .email(comment.getEmail())
                .website(comment.getWebsite())
                .content(comment.getContent())
                .status(comment.getStatus().name())
                .createdAt(comment.getCreatedAt())
                .replies(new ArrayList<>())
                .build();
    }

    private CommentVO toVOWithReplies(Comment comment, Map<String, List<Comment>> childrenMap) {
        CommentVO vo = toVO(comment);
        List<Comment> children = childrenMap.get(comment.getId());
        if (children != null) {
            vo.setReplies(children.stream()
                    .map(c -> toVOWithReplies(c, childrenMap))
                    .collect(Collectors.toList()));
        }
        return vo;
    }
}
