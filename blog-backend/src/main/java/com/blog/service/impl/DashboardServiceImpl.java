package com.blog.service.impl;

import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.repository.ArticleRepository;
import com.blog.repository.CategoryRepository;
import com.blog.repository.CommentRepository;
import com.blog.service.DashboardService;
import com.blog.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;

    @Override
    public DashboardVO getDashboardData() {
        long totalArticles = articleRepository.count();
        long publishedArticles = articleRepository.countByStatus(Article.ArticleStatus.PUBLISHED);
        long totalComments = commentRepository.count();
        long pendingComments = commentRepository.countByStatus(Comment.CommentStatus.PENDING);
        long totalCategories = categoryRepository.count();

        // Calculate total views
        long totalViews = articleRepository.findAll().stream()
                .mapToLong(Article::getViewCount)
                .sum();

        return DashboardVO.builder()
                .totalArticles(totalArticles)
                .publishedArticles(publishedArticles)
                .totalComments(totalComments)
                .pendingComments(pendingComments)
                .totalViews(totalViews)
                .totalCategories(totalCategories)
                .build();
    }
}
