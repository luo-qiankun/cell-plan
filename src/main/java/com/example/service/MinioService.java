package com.example.service;

import com.example.entity.FileInfo;
import com.example.repository.FileInfoRepository;
import io.minio.*;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * MinIO 文件服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {
    
    private final MinioClient minioClient;
    private final FileInfoRepository fileInfoRepository;
    
    @Value("${minio.bucket-name}")
    private String bucketName;
    
    /**
     * 初始化存储桶（如果不存在则创建）
     */
    public void initBucket() {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build());
            
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build());
                log.info("存储桶创建成功: {}", bucketName);
            } else {
                log.info("存储桶已存在: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("初始化存储桶失败", e);
            throw new RuntimeException("初始化存储桶失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 上传文件到 MinIO
     * 
     * @param file 上传的文件
     * @param description 文件描述（可选）
     * @return 文件信息
     */
    public FileInfo uploadFile(MultipartFile file, String description) throws IOException {
        try {
            String originalFilename = file.getOriginalFilename();
            Long fileSize = file.getSize();

            // 如果数据库中已存在同名且同大小的文件，则认为是重复文件，跳过上传
            if (originalFilename != null && fileSize != null) {
                Optional<FileInfo> existed = fileInfoRepository
                        .findFirstByOriginalFilenameAndFileSize(originalFilename, fileSize);
                if (existed.isPresent()) {
                    log.warn("检测到重复文件，跳过上传: name={}, size={}", originalFilename, fileSize);
                    return existed.get();
                }
            }

            // 确保存储桶存在
            initBucket();
            
            // 生成唯一的对象名称
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String uuid = UUID.randomUUID().toString().substring(0, 8);
            String objectName = String.format("%s/%s_%s%s", 
                    timestamp.substring(0, 8), // 日期目录
                    timestamp,
                    uuid,
                    extension);
            
            // 上传文件到 MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());
            
            log.info("文件上传成功到 MinIO: bucket={}, object={}", bucketName, objectName);
            
            // 保存文件信息到数据库
            FileInfo fileInfo = new FileInfo();
            fileInfo.setOriginalFilename(originalFilename);
            fileInfo.setObjectName(objectName);
            fileInfo.setBucketName(bucketName);
            fileInfo.setFileSize(file.getSize());
            fileInfo.setContentType(file.getContentType());
            fileInfo.setDescription(description);
            fileInfo.setIsProcessed(false);
            //默认待处理
            fileInfo.setProcessStatus(1);
            
            FileInfo savedFileInfo = fileInfoRepository.save(fileInfo);
            log.info("文件信息已保存到数据库，ID: {}", savedFileInfo.getId());
            
            return savedFileInfo;
            
        } catch (MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
            log.error("上传文件到 MinIO 失败", e);
            throw new IOException("上传文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 批量上传文件到 MinIO，并关联业务ID
     * 
     * @param files 上传的文件列表
     * @param businessId 业务ID
     * @param description 文件描述（可选）
     * @return 文件信息列表
     */
    public List<FileInfo> uploadFiles(List<MultipartFile> files, String businessId, String description) throws IOException {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("文件列表不能为空");
        }
        
        List<FileInfo> fileInfoList = new ArrayList<>();
        
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                log.warn("跳过空文件");
                continue;
            }
            
            String originalFilename = file.getOriginalFilename();
            Long fileSize = file.getSize();

            // 如果数据库中已存在同名且同大小的文件，则认为是重复文件，跳过上传
            if (originalFilename != null && fileSize != null) {
                Optional<FileInfo> existed = fileInfoRepository
                        .findFirstByOriginalFilenameAndFileSize(originalFilename, fileSize);
                if (existed.isPresent()) {
                    log.warn("检测到重复文件，跳过上传: name={}, size={}", originalFilename, fileSize);
                    continue;
                }
            }

            try {
                // 确保存储桶存在
                initBucket();
                
                // 生成唯一的对象名称
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String uuid = UUID.randomUUID().toString().substring(0, 8);
                String objectName = String.format("%s/%s_%s%s", 
                        timestamp.substring(0, 8), // 日期目录
                        timestamp,
                        uuid,
                        extension);
                
                // 上传文件到 MinIO
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                .stream(file.getInputStream(), file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build());
                
                log.info("文件上传成功到 MinIO: bucket={}, object={}", bucketName, objectName);
                
                // 保存文件信息到数据库
                FileInfo fileInfo = new FileInfo();
                fileInfo.setOriginalFilename(originalFilename);
                fileInfo.setObjectName(objectName);
                fileInfo.setBucketName(bucketName);
                fileInfo.setFileSize(fileSize);
                fileInfo.setContentType(file.getContentType());
                fileInfo.setDescription(description);
                fileInfo.setBusinessId(businessId);
                fileInfo.setIsProcessed(false);
                fileInfo.setProcessStatus(0);
                
                FileInfo savedFileInfo = fileInfoRepository.save(fileInfo);
                log.info("文件信息已保存到数据库，ID: {}, 业务ID: {}", savedFileInfo.getId(), businessId);
                
                fileInfoList.add(savedFileInfo);
                
            } catch (MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
                log.error("上传文件到 MinIO 失败: {}", originalFilename, e);
                throw new IOException("上传文件失败: " + e.getMessage(), e);
            }
        }
        
        return fileInfoList;
    }
    
    /**
     * 从 MinIO 下载文件
     * 
     * @param objectName 对象名称
     * @return 文件输入流
     */
    public InputStream downloadFile(String objectName) throws IOException {
        try {
            GetObjectResponse response = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build());
            
            log.info("文件下载成功: bucket={}, object={}", bucketName, objectName);
            return response;
            
        } catch (MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
            log.error("从 MinIO 下载文件失败: object={}", objectName, e);
            throw new IOException("下载文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据文件ID下载文件
     * 
     * @param fileId 文件ID
     * @return 文件输入流和文件信息
     */
    public FileDownloadResult downloadFileById(Long fileId) throws IOException {
        Optional<FileInfo> fileInfoOpt = fileInfoRepository.findById(fileId);
        if (!fileInfoOpt.isPresent()) {
            throw new IOException("文件不存在，ID: " + fileId);
        }
        
        FileInfo fileInfo = fileInfoOpt.get();
        InputStream inputStream = downloadFile(fileInfo.getObjectName());
        
        return new FileDownloadResult(inputStream, fileInfo);
    }
    
    /**
     * 删除文件
     * 
     * @param objectName 对象名称
     */
    public void deleteFile(String objectName) throws IOException {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build());
            
            log.info("文件删除成功: bucket={}, object={}", bucketName, objectName);
            
            // 从数据库删除文件信息
            Optional<FileInfo> fileInfoOpt = fileInfoRepository.findByObjectName(objectName);
            if (fileInfoOpt.isPresent()) {
                fileInfoRepository.delete(fileInfoOpt.get());
                log.info("文件信息已从数据库删除，ID: {}", fileInfoOpt.get().getId());
            }
            
        } catch (MinioException | InvalidKeyException | NoSuchAlgorithmException e) {
            log.error("从 MinIO 删除文件失败: object={}", objectName, e);
            throw new IOException("删除文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据文件ID删除文件
     * 
     * @param fileId 文件ID
     */
    public void deleteFileById(Long fileId) throws IOException {
        Optional<FileInfo> fileInfoOpt = fileInfoRepository.findById(fileId);
        if (!fileInfoOpt.isPresent()) {
            throw new IOException("文件不存在，ID: " + fileId);
        }
        
        FileInfo fileInfo = fileInfoOpt.get();
        deleteFile(fileInfo.getObjectName());
    }
    
    /**
     * 获取文件信息
     * 
     * @param fileId 文件ID
     * @return 文件信息
     */
    public Optional<FileInfo> getFileInfo(Long fileId) {
        return fileInfoRepository.findById(fileId);
    }
    
    /**
     * 获取所有文件信息
     * 
     * @return 文件信息列表
     */
    public List<FileInfo> getAllFileInfo() {
        return fileInfoRepository.findAll();
    }

    /**
     * 根据业务ID获取文件列表（按创建时间倒序）
     */
    public List<FileInfo> getFilesByBusinessId(String businessId) {
        if (businessId == null || businessId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return fileInfoRepository.findByBusinessIdOrderByCreatedAtDesc(businessId.trim());
    }

    /**
     * 保存文件信息
     */
    public FileInfo saveFileInfo(FileInfo fileInfo) {
        return fileInfoRepository.save(fileInfo);
    }
    
    /**
     * 文件下载结果类
     */
    public static class FileDownloadResult {
        private final InputStream inputStream;
        private final FileInfo fileInfo;
        
        public FileDownloadResult(InputStream inputStream, FileInfo fileInfo) {
            this.inputStream = inputStream;
            this.fileInfo = fileInfo;
        }
        
        public InputStream getInputStream() {
            return inputStream;
        }
        
        public FileInfo getFileInfo() {
            return fileInfo;
        }
    }
}

