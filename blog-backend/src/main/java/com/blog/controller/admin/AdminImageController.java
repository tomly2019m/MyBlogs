package com.blog.controller.admin;

import com.blog.service.ImageService;
import com.blog.vo.ApiResponse;
import com.blog.vo.ImageUploadVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/admin/images")
@RequiredArgsConstructor
public class AdminImageController {

    private final ImageService imageService;

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public ApiResponse<ImageUploadVO> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        ImageUploadVO result = imageService.uploadImage(file);
        return ApiResponse.success(result);
    }
}
