package com.blog.service.impl;

import com.blog.config.RedisConfig.CacheNames;
import com.blog.dto.CategoryRequest;
import com.blog.entity.Category;
import com.blog.exception.BusinessException;
import com.blog.repository.ArticleRepository;
import com.blog.repository.CategoryRepository;
import com.blog.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    @Override
    @CacheEvict(value = CacheNames.CATEGORY, allEntries = true)
    public Category createCategory(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setSlug(StringUtils.hasText(request.getSlug()) ?
                request.getSlug() : generateSlug(request.getName()));
        category.setDescription(request.getDescription());
        category.setOrder(request.getOrder());

        if (categoryRepository.existsBySlug(category.getSlug())) {
            throw new BusinessException("分类别名已存在");
        }

        return categoryRepository.save(category);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = CacheNames.CATEGORY, key = "#id"),
            @CacheEvict(value = CacheNames.CATEGORY, key = "'all'")
    })
    public Category updateCategory(String id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));

        category.setName(request.getName());
        if (StringUtils.hasText(request.getSlug()) && !request.getSlug().equals(category.getSlug())) {
            if (categoryRepository.existsBySlug(request.getSlug())) {
                throw new BusinessException("分类别名已存在");
            }
            category.setSlug(request.getSlug());
        }
        category.setDescription(request.getDescription());
        category.setOrder(request.getOrder());

        return categoryRepository.save(category);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = CacheNames.CATEGORY, key = "#id"),
            @CacheEvict(value = CacheNames.CATEGORY, key = "'all'")
    })
    public void deleteCategory(String id) {
        if (!categoryRepository.existsById(id)) {
            throw new BusinessException("分类不存在");
        }

        long articleCount = articleRepository.countByCategoryId(id);
        if (articleCount > 0) {
            throw new BusinessException("该分类下还有文章，无法删除");
        }

        categoryRepository.deleteById(id);
    }

    @Override
    @Cacheable(value = CacheNames.CATEGORY, key = "#id")
    public Category getCategoryById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));
    }

    @Override
    @Cacheable(value = CacheNames.CATEGORY, key = "'slug:' + #slug")
    public Category getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("分类不存在"));
    }

    @Override
    @Cacheable(value = CacheNames.CATEGORY, key = "'all'")
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByOrderAsc();
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-|-$", "");
    }
}
