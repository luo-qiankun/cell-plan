package com.example.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量上传文件请求DTO
 */
@Data
public class FileBatchUploadRequest {
    
    /**
     * 业务ID（必填）
     */
    @NotBlank(message = "业务ID不能为空")
    @Size(max = 100, message = "业务ID长度不能超过100个字符")
    private String businessId;
    
    /**
     * 上传的文件列表（必填）
     */
    @NotEmpty(message = "文件列表不能为空")
    private List<MultipartFile> files;
    
    /**
     * 文件描述（可选）
     */
    @Size(max = 500, message = "文件描述长度不能超过500个字符")
    private String description;
}

