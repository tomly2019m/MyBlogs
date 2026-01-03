package com.blog.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "articles")
public class Article {

    @Id
    private String id;

    @TextIndexed(weight = 3)
    private String title;

    @Indexed(unique = true)
    private String slug;

    @TextIndexed
    private String content;

    private String summary;

    private String coverImage;

    private String categoryId;

    private List<String> tags = new ArrayList<>();

    private ArticleStatus status = ArticleStatus.DRAFT;

    private Integer viewCount = 0;

    private Integer likeCount = 0;

    private Boolean isTop = false;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private LocalDateTime publishedAt;

    public enum ArticleStatus {
        DRAFT, PUBLISHED
    }
}
