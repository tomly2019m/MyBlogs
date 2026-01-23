package com.blog.service;

import java.util.List;

public interface ArticleExportService {

    /**
     * 导出单篇文章为 Markdown 格式
     * @param id 文章ID
     * @return Markdown 内容
     */
    String exportArticleAsMarkdown(String id);

    /**
     * 获取文章导出文件名
     * @param id 文章ID
     * @return 文件名（不含扩展名）
     */
    String getExportFileName(String id);

    /**
     * 批量导出文章为 ZIP 字节数组
     * @param ids 文章ID列表
     * @return ZIP 文件字节数组
     */
    byte[] exportArticlesAsZip(List<String> ids);
}
