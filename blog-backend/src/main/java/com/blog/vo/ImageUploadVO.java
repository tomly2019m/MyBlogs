package com.blog.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageUploadVO {
    private String url;
    private String filename;
    private String originalFilename;
    private Long size;
    private String contentType;
}
