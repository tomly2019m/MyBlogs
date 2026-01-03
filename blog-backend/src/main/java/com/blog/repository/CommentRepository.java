package com.blog.repository;

import com.blog.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByArticleIdAndStatusOrderByCreatedAtDesc(String articleId, Comment.CommentStatus status);

    Page<Comment> findByStatus(Comment.CommentStatus status, Pageable pageable);

    Page<Comment> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(Comment.CommentStatus status);

    long countByArticleId(String articleId);
}
