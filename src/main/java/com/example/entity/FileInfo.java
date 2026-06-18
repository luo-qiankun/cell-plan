package com.example.entity;

import com.example.config.SnowflakeIdGenerator;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 文件信息实体类 - 用于记录 MinIO 中的文件信息
 */
@Data
@Entity
@Table(name = "file_info")
public class FileInfo {
    
    @Id
    private Long id = SnowflakeIdGenerator.nextIdStatic();
    
    /**
     * 原始文件名
     */
    @Column(name = "original_filename", nullable = false)
    private String originalFilename;
    
    /**
     * MinIO 中的对象名称（路径）
     */
    @Column(name = "object_name", nullable = false, unique = true)
    private String objectName;
    
    /**
     * 存储桶名称
     */
    @Column(name = "bucket_name", nullable = false)
    private String bucketName;
    
    /**
     * 文件大小（字节）
     */
    @Column(name = "file_size")
    private Long fileSize;
    
    /**
     * 文件类型（MIME类型）
     */
    @Column(name = "content_type")
    private String contentType;
    
    /**
     * 文件描述或备注
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 业务ID（用于关联其他业务实体，可为空）
     */
    @Column(name = "business_id", length = 100)
    private String businessId;
    
    /**
     * 是否已处理（兼容旧逻辑，true-已处理，false-未处理）
     */
    @Column(name = "is_processed", nullable = false, columnDefinition = "BIT DEFAULT 0")
    private Boolean isProcessed = false;
    
    /**
     * 处理状态：0-未处理，1-待处理，2-已处理（默认未处理）
     */
    @Column(name = "process_status", nullable = false, columnDefinition = "TINYINT DEFAULT 0")
    private Integer processStatus = 0;
    
    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

