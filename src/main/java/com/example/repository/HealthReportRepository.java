package com.example.repository;

import com.example.entity.HealthReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 体检报告数据访问接口
 */
@Repository
public interface HealthReportRepository extends JpaRepository<HealthReport, Long> {
    
    /**
     * 根据用户ID查找体检报告
     */
    List<HealthReport> findByUserId(Long userId);
    
    /**
     * 根据用户ID分页查找体检报告
     */
    Page<HealthReport> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和姓名查找体检报告
     */
    List<HealthReport> findByUserIdAndNameContainingIgnoreCase(Long userId, String name);
    
    /**
     * 根据用户ID和姓名分页查找体检报告
     */
    Page<HealthReport> findByUserIdAndNameContainingIgnoreCase(Long userId, String name, Pageable pageable);
    
    /**
     * 根据姓名查找体检报告
     */
    List<HealthReport> findByNameContainingIgnoreCase(String name);
    
    /**
     * 根据姓名分页查找体检报告
     */
    Page<HealthReport> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    /**
     * 根据创建时间范围查找体检报告
     */
    List<HealthReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据创建时间范围分页查找体检报告
     */
    Page<HealthReport> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 根据用户ID和创建时间范围查找体检报告
     */
    @Query("SELECT h FROM HealthReport h WHERE " +
           "h.userId = :userId AND " +
           "(:startTime IS NULL OR h.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR h.createdAt <= :endTime)")
    Page<HealthReport> findByUserIdAndDateRange(@Param("userId") Long userId,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime,
                                                Pageable pageable);
    
    /**
     * 根据用户ID、姓名和创建时间范围查找体检报告
     */
    @Query("SELECT h FROM HealthReport h WHERE " +
           "h.userId = :userId AND " +
           "(:name IS NULL OR LOWER(h.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:startTime IS NULL OR h.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR h.createdAt <= :endTime)")
    Page<HealthReport> findByUserIdAndNameAndDateRange(@Param("userId") Long userId,
                                                        @Param("name") String name,
                                                        @Param("startTime") LocalDateTime startTime,
                                                        @Param("endTime") LocalDateTime endTime,
                                                        Pageable pageable);
    
    /**
     * 根据姓名和创建时间范围查找体检报告
     */
    @Query("SELECT h FROM HealthReport h WHERE " +
           "(:name IS NULL OR LOWER(h.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:startTime IS NULL OR h.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR h.createdAt <= :endTime)")
    Page<HealthReport> findByNameAndDateRange(@Param("name") String name, 
                                            @Param("startTime") LocalDateTime startTime, 
                                            @Param("endTime") LocalDateTime endTime, 
                                            Pageable pageable);
    
    /**
     * 根据用户ID获取最新的体检报告
     */
    List<HealthReport> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 获取最新的体检报告
     */
    List<HealthReport> findTop10ByOrderByCreatedAtDesc();
    
    /**
     * 根据文件ID查找体检报告
     */
    HealthReport findByFileId(String fileId);
}
