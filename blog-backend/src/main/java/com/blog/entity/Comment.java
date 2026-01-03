package com.blog.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "comments")
public class Comment {

    @Id
    private String id;

    @Indexed
    private String articleId;

    private String parentId;

    private String nickname;

    private String email;

    private String website;

    private String content;

    private CommentStatus status = CommentStatus.PENDING;

    private String ip;

    private String userAgent;

    @CreatedDate
    private LocalDateTime createdAt;

    public enum CommentStatus {
        PENDING, APPROVED, SPAM
    }
}
