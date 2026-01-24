package com.blog.service;

import com.blog.vo.ImageUploadVO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ImageService {
    /**
     * 上传图片
     * @param file 图片文件
     * @return 上传结果
     */
    ImageUploadVO uploadImage(MultipartFile file) throws IOException;

    /**
     * 加载图片资源
     * @param filename 文件名
     * @return 图片资源
     */
    Resource loadImage(String filename) throws IOException;

    /**
     * 删除图片
     * @param filename 文件名
     */
    void deleteImage(String filename) throws IOException;
}
