package com.blog.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ExportRequest {

    @NotEmpty(message = "请选择要导出的文章")
    private List<String> ids;
}
