package com.blog.service.impl;

import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.exception.BusinessException;
import com.blog.repository.ArticleRepository;
import com.blog.repository.CategoryRepository;
import com.blog.service.ArticleExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class ArticleExportServiceImpl implements ArticleExportService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String exportArticleAsMarkdown(String id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));
        return buildMarkdownContent(article);
    }

    @Override
    public String getExportFileName(String id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("文章不存在"));
        return sanitizeFileName(article.getTitle());
    }

    @Override
    public byte[] exportArticlesAsZip(List<String> ids) {
        List<Article> articles = articleRepository.findAllById(ids);

        if (articles.isEmpty()) {
            throw new BusinessException("未找到要导出的文章");
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            for (Article article : articles) {
                String fileName = sanitizeFileName(article.getTitle()) + ".md";
                String content = buildMarkdownContent(article);

                ZipEntry entry = new ZipEntry(fileName);
                zos.putNextEntry(entry);
                zos.write(content.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }

            zos.finish();
            return baos.toByteArray();

        } catch (IOException e) {
            throw new BusinessException("导出文章失败: " + e.getMessage());
        }
    }

    /**
     * 构建 Markdown 文件内容（包含 Front Matter 元数据）
     */
    private String buildMarkdownContent(Article article) {
        StringBuilder sb = new StringBuilder();

        // 添加 YAML Front Matter
        sb.append("---\n");
        sb.append("title: \"").append(escapeYaml(article.getTitle())).append("\"\n");
        sb.append("slug: ").append(article.getSlug()).append("\n");
        sb.append("status: ").append(article.getStatus().name()).append("\n");

        // 分类信息
        if (StringUtils.hasText(article.getCategoryId())) {
            String categoryName = categoryRepository.findById(article.getCategoryId())
                    .map(Category::getName)
                    .orElse("");
            if (StringUtils.hasText(categoryName)) {
                sb.append("category: \"").append(escapeYaml(categoryName)).append("\"\n");
            }
        }

        // 标签
        if (article.getTags() != null && !article.getTags().isEmpty()) {
            sb.append("tags:\n");
            for (String tag : article.getTags()) {
                sb.append("  - \"").append(escapeYaml(tag)).append("\"\n");
            }
        }

        // 时间信息
        if (article.getCreatedAt() != null) {
            sb.append("created_at: ").append(article.getCreatedAt().format(DATE_FORMATTER)).append("\n");
        }
        if (article.getPublishedAt() != null) {
            sb.append("published_at: ").append(article.getPublishedAt().format(DATE_FORMATTER)).append("\n");
        }
        if (article.getUpdatedAt() != null) {
            sb.append("updated_at: ").append(article.getUpdatedAt().format(DATE_FORMATTER)).append("\n");
        }

        // 封面图
        if (StringUtils.hasText(article.getCoverImage())) {
            sb.append("cover_image: ").append(article.getCoverImage()).append("\n");
        }

        // 摘要
        if (StringUtils.hasText(article.getSummary())) {
            sb.append("summary: |\n");
            for (String line : article.getSummary().split("\n")) {
                sb.append("  ").append(line).append("\n");
            }
        }

        sb.append("---\n\n");

        // 添加正文内容
        sb.append(article.getContent() != null ? article.getContent() : "");

        return sb.toString();
    }

    /**
     * 清理文件名中的非法字符
     */
    private String sanitizeFileName(String fileName) {
        if (fileName == null) return "untitled";
        return fileName.replaceAll("[\\\\/:*?\"<>|]", "_")
                .replaceAll("\\s+", "_")
                .trim();
    }

    /**
     * 转义 YAML 字符串中的特殊字符
     */
    private String escapeYaml(String value) {
        if (value == null) return "";
        return value.replace("\"", "\\\"").replace("\n", "\\n");
    }
}
