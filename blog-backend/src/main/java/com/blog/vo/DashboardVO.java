package com.blog.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardVO {

    private long totalArticles;
    private long publishedArticles;
    private long totalComments;
    private long pendingComments;
    private long totalViews;
    private long totalCategories;
}
