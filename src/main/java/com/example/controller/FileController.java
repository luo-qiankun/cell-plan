package com.example.controller;

import com.example.dto.FileBatchUploadRequest;
import com.example.entity.FileInfo;
import com.example.service.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

import java.io.IOException;
import java.util.Objects;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 文件上传下载控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Validated
public class FileController {
    
    private final MinioService minioService;
    
    /**
     * 对文件名进行URL编码，解决中文文件名在HTTP头中的问题
     */
    private String encodeFileName(String fileName) {
        try {
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            log.warn("文件名编码失败，使用原始文件名: {}", fileName, e);
            return fileName;
        }
    }
    
    /**
     * 上传文件到 MinIO
     * 
     * @param file 上传的文件
     * @param description 文件描述（可选）
     * @return 文件信息
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("文件不能为空");
            }
            
            FileInfo fileInfo = minioService.uploadFile(file, description);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("fileInfo", fileInfo);
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("系统错误: " + e.getMessage());
        }
    }
    
    /**
     * 批量上传文件到 MinIO，并关联业务ID
     * 
     * @param request 批量上传文件请求对象
     * @return 文件信息列表
     */
    @PostMapping("/upload/batch")
    public ResponseEntity<?> uploadFiles(@Valid @ModelAttribute FileBatchUploadRequest request) {
        
        try {
            if (request.getBusinessId() == null || request.getBusinessId().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("业务ID不能为空");
            }
            
            if (request.getFiles() == null || request.getFiles().isEmpty()) {
                return ResponseEntity.badRequest().body("文件列表不能为空");
            }
            
            // 过滤空文件
            List<MultipartFile> validFiles = new ArrayList<>();
            for (MultipartFile file : request.getFiles()) {
                if (file != null && !file.isEmpty()) {
                    validFiles.add(file);
                }
            }
            
            if (validFiles.isEmpty()) {
                return ResponseEntity.badRequest().body("没有有效的文件");
            }
            
            List<FileInfo> fileInfoList = minioService.uploadFiles(validFiles, request.getBusinessId(), request.getDescription());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("businessId", request.getBusinessId());
            response.put("fileCount", fileInfoList.size());
            response.put("fileInfoList", fileInfoList);
            
            log.info("批量上传文件成功，业务ID: {}, 文件数量: {}", request.getBusinessId(), fileInfoList.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.error("参数错误", e);
            return ResponseEntity.badRequest().body("参数错误: " + e.getMessage());
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("系统错误: " + e.getMessage());
        }
    }
    
    /**
     * 根据文件ID下载文件
     * 
     * @param fileId 文件ID
     * @return 文件流
     */
    @GetMapping("/download/{fileId}")
    public ResponseEntity<?> downloadFile(@PathVariable Long fileId) {
        try {
            MinioService.FileDownloadResult result = minioService.downloadFileById(fileId);
            FileInfo fileInfo = result.getFileInfo();
            
            // 读取文件流到字节数组
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] data = new byte[8192];
            int nRead;
            try (java.io.InputStream inputStream = result.getInputStream()) {
                while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                    buffer.write(data, 0, nRead);
                }
            }
            byte[] fileBytes = buffer.toByteArray();
            
            // 设置响应头
            String fileName = fileInfo.getOriginalFilename();
            if (fileName == null || fileName.isEmpty()) {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                fileName = "file_" + timestamp;
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentDispositionFormData("attachment", encodeFileName(fileName));
            
            // 根据文件类型设置 Content-Type
            MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
            if (fileInfo.getContentType() != null && !fileInfo.getContentType().isEmpty()) {
                try {
                    mediaType = MediaType.parseMediaType(fileInfo.getContentType());
                } catch (Exception e) {
                    log.warn("无法解析 Content-Type: {}", fileInfo.getContentType());
                }
            }
            headers.setContentType(mediaType);
            headers.setContentLength(fileBytes.length);
            
            log.info("文件下载成功，ID: {}, 文件名: {}", fileId, fileName);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileBytes);
                    
        } catch (IOException e) {
            log.error("文件下载失败，ID: {}", fileId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("文件下载失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("系统错误: " + e.getMessage());
        }
    }

    /**
     * 预览PDF文件（inline）
     */
    @GetMapping("/preview/{fileId}")
    public ResponseEntity<?> previewPdf(@PathVariable Long fileId) {
        try {
            MinioService.FileDownloadResult result = minioService.downloadFileById(fileId);
            FileInfo fileInfo = result.getFileInfo();

            String filename = fileInfo.getOriginalFilename();
            boolean isPdf = (fileInfo.getContentType() != null && fileInfo.getContentType().toLowerCase().contains("pdf"))
                    || (filename != null && filename.toLowerCase().endsWith(".pdf"));
            if (!isPdf) {
                return ResponseEntity.badRequest().body("仅支持预览PDF文件");
            }

            // 读取文件流到字节数组
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] data = new byte[8192];
            int nRead;
            try (java.io.InputStream inputStream = result.getInputStream()) {
                while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                    buffer.write(data, 0, nRead);
                }
            }
            byte[] fileBytes = buffer.toByteArray();

            HttpHeaders headers = new HttpHeaders();
            String fileName = filename != null ? filename : "preview.pdf";
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + encodeFileName(fileName) + "\"");
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentLength(fileBytes.length);

            log.info("文件预览成功，ID: {}, 文件名: {}", fileId, fileName);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileBytes);
        } catch (IOException e) {
            log.error("PDF预览失败，ID: {}", fileId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("PDF预览失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("系统错误: " + e.getMessage());
        }
    }
    
    /**
     * 获取文件信息
     * 
     * @param fileId 文件ID
     * @return 文件信息
     */
    @GetMapping("/{fileId}")
    public ResponseEntity<?> getFileInfo(@PathVariable Long fileId) {
        try {
            Optional<FileInfo> fileInfoOpt = minioService.getFileInfo(fileId);
            if (fileInfoOpt.isPresent()) {
                return ResponseEntity.ok(fileInfoOpt.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("获取文件信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取文件信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有文件信息列表（分页）
     * 
     * @param page 页码（从0开始）
     * @param size 每页大小
     * @return 文件信息列表
     */
    @GetMapping("/list")
    public ResponseEntity<?> getFileList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            // 这里需要添加分页查询方法到 Repository 和 Service
            // 暂时返回所有文件
            List<FileInfo> fileList = minioService.getAllFileInfo();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", fileList);
            response.put("total", fileList.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("获取文件列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取文件列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据业务ID获取文件列表
     */
    @GetMapping("/business/{businessId}")
    public ResponseEntity<?> getFilesByBusinessId(@PathVariable String businessId) {
        try {
            if (businessId == null || businessId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("业务ID不能为空");
            }
            List<FileInfo> fileList = minioService.getFilesByBusinessId(businessId.trim());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("businessId", businessId);
            response.put("data", fileList);
            response.put("total", fileList.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据业务ID获取文件列表失败，businessId={}", businessId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取文件列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新文件处理状态（0-未处理，1-待处理，2-已处理），已处理状态不可修改
     */
    @PatchMapping("/{fileId}/status")
    public ResponseEntity<?> updateFileStatus(
            @PathVariable Long fileId,
            @RequestBody Map<String, Object> body) {
        try {
            if (!body.containsKey("status")) {
                return ResponseEntity.badRequest().body("缺少status字段");
            }
            Integer status = null;
            Object val = body.get("status");
            if (val instanceof Number) {
                status = ((Number) val).intValue();
            } else if (val instanceof String) {
                try {
                    status = Integer.parseInt((String) val);
                } catch (NumberFormatException ignore) { }
            }
            if (status == null || status < 0 || status > 2) {
                return ResponseEntity.badRequest().body("status只能是0、1或2");
            }

            Optional<FileInfo> fileInfoOpt = minioService.getFileInfo(fileId);
            if (!fileInfoOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            FileInfo fileInfo = fileInfoOpt.get();

            Integer currentStatus = fileInfo.getProcessStatus();
            if (currentStatus == null) {
                currentStatus = 0;
            }

            // 规则：只能从未处理(0)改为待处理(1)，其他情况拒绝；已处理(2)或待处理(1)均不可修改
            if (Objects.equals(currentStatus, 2)) {
                return ResponseEntity.badRequest().body("已处理文件不可修改状态");
            }
            if (Objects.equals(currentStatus, 1)) {
                return ResponseEntity.badRequest().body("待处理文件不可再次修改");
            }
            if (!(Objects.equals(currentStatus, 0) && status == 1)) {
                return ResponseEntity.badRequest().body("仅允许将未处理改为待处理");
            }

            fileInfo.setProcessStatus(status);
            fileInfo.setIsProcessed(false);
            FileInfo saved = minioService.saveFileInfo(fileInfo);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("data", saved);
            resp.put("message", "状态更新成功");
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            log.error("更新文件状态失败，ID: {}", fileId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("更新文件状态失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     * 
     * @param fileId 文件ID
     * @return 删除结果
     */
    @DeleteMapping("/{fileId}")
    public ResponseEntity<?> deleteFile(@PathVariable Long fileId) {
        try {
            minioService.deleteFileById(fileId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文件删除成功");
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            log.error("文件删除失败，ID: {}", fileId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件删除失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("系统错误: " + e.getMessage());
        }
    }
}

