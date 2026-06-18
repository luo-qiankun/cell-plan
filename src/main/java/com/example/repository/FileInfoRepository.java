package com.example.repository;

import com.example.entity.FileInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 文件信息数据访问接口
 */
@Repository
public interface FileInfoRepository extends JpaRepository<FileInfo, Long> {
    
    /**
     * 根据对象名称查找文件信息
     */
    Optional<FileInfo> findByObjectName(String objectName);
    
    /**
     * 根据存储桶名称查找文件信息
     */
    List<FileInfo> findByBucketName(String bucketName);
    
    /**
     * 根据存储桶名称分页查找文件信息
     */
    Page<FileInfo> findByBucketName(String bucketName, Pageable pageable);
    
    /**
     * 根据原始文件名查找文件信息
     */
    List<FileInfo> findByOriginalFilenameContainingIgnoreCase(String filename);
    
    /**
     * 根据创建时间范围查找文件信息
     */
    List<FileInfo> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据创建时间范围分页查找文件信息
     */
    Page<FileInfo> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 根据原始文件名和创建时间范围查找文件信息
     */
    @Query("SELECT f FROM FileInfo f WHERE " +
           "(:filename IS NULL OR LOWER(f.originalFilename) LIKE LOWER(CONCAT('%', :filename, '%'))) AND " +
           "(:startTime IS NULL OR f.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR f.createdAt <= :endTime)")
    Page<FileInfo> findByFilenameAndDateRange(@Param("filename") String filename, 
                                               @Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime, 
                                               Pageable pageable);
    
    /**
     * 获取最新的文件信息
     */
    List<FileInfo> findTop10ByOrderByCreatedAtDesc();
    
    /**
     * 查询所有未处理的文件
     */
    List<FileInfo> findByIsProcessedFalse();
    
    /**
     * 按处理状态查询文件
     */
    List<FileInfo> findByProcessStatus(Integer processStatus);
    
    /**
     * 根据业务ID查询未处理的文件
     */
    List<FileInfo> findByBusinessIdAndIsProcessedFalse(String businessId);

    /**
     * 根据业务ID查询所有文件（按创建时间倒序）
     */
    List<FileInfo> findByBusinessIdOrderByCreatedAtDesc(String businessId);

    /**
     * 根据原始文件名和文件大小查找文件信息（用于避免重复上传）
     */
    Optional<FileInfo> findFirstByOriginalFilenameAndFileSize(String originalFilename, Long fileSize);
}

