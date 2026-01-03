package com.blog.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentVO {

    private String id;
    private String articleId;
    private String parentId;
    private String nickname;
    private String email;
    private String website;
    private String content;
    private String status;
    private LocalDateTime createdAt;
    private List<CommentVO> replies;
}
