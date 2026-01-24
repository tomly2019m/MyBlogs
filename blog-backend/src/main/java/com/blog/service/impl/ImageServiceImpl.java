package com.blog.service.impl;

import com.blog.config.UploadConfig;
import com.blog.exception.BusinessException;
import com.blog.service.ImageService;
import com.blog.vo.ImageUploadVO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageServiceImpl implements ImageService {

    private final UploadConfig uploadConfig;

    @PostConstruct
    public void init() {
        try {
            Path uploadPath = Paths.get(uploadConfig.getPath());
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadPath.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to create upload directory", e);
        }
    }

    @Override
    public ImageUploadVO uploadImage(MultipartFile file) throws IOException {
        // 验证文件是否为空
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !uploadConfig.getAllowedTypes().contains(contentType)) {
            throw new BusinessException("不支持的文件类型: " + contentType);
        }

        // 验证文件大小
        if (file.getSize() > uploadConfig.getMaxSize()) {
            throw new BusinessException("文件大小超过限制（最大 10MB）");
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else {
            // 根据 content type 推断扩展名
            extension = switch (contentType) {
                case "image/jpeg" -> ".jpg";
                case "image/png" -> ".png";
                case "image/gif" -> ".gif";
                case "image/webp" -> ".webp";
                default -> ".jpg";
            };
        }
        String filename = UUID.randomUUID().toString() + extension;

        // 保存文件
        Path uploadPath = Paths.get(uploadConfig.getPath());
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        log.info("Image uploaded successfully: {}", filename);

        return ImageUploadVO.builder()
                .url("/api/images/" + filename)
                .filename(filename)
                .originalFilename(originalFilename)
                .size(file.getSize())
                .contentType(contentType)
                .build();
    }

    @Override
    public Resource loadImage(String filename) throws IOException {
        // 安全检查：防止路径遍历攻击
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new BusinessException("非法的文件名");
        }

        Path filePath = Paths.get(uploadConfig.getPath()).resolve(filename);
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() && resource.isReadable()) {
            return resource;
        }

        throw new BusinessException("图片不存在: " + filename);
    }

    @Override
    public void deleteImage(String filename) throws IOException {
        // 安全检查：防止路径遍历攻击
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new BusinessException("非法的文件名");
        }

        Path filePath = Paths.get(uploadConfig.getPath()).resolve(filename);
        Files.deleteIfExists(filePath);
        log.info("Image deleted: {}", filename);
    }
}
