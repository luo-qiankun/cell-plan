package com.example.repository;

import com.example.entity.HealthCheck;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康体检结果数据访问接口
 */
@Repository
public interface HealthCheckRepository extends JpaRepository<HealthCheck, Long> {
    
    /**
     * 根据用户ID查找体检记录
     */
    List<HealthCheck> findByUserId(Long userId);
    
    /**
     * 根据用户ID分页查找体检记录
     */
    Page<HealthCheck> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和报告日期查找体检记录
     */
    List<HealthCheck> findByUserIdAndReportTime(Long userId, String reportTime);
    
    /**
     * 根据创建时间范围查找体检记录
     */
    List<HealthCheck> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据创建时间范围分页查找体检记录
     */
    Page<HealthCheck> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 根据用户ID和创建时间范围查找体检记录
     */
    @Query("SELECT h FROM HealthCheck h WHERE " +
           "h.userId = :userId AND " +
           "(:startTime IS NULL OR h.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR h.createdAt <= :endTime)")
    Page<HealthCheck> findByUserIdAndDateRange(@Param("userId") Long userId,
                                                @Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime,
                                                Pageable pageable);
    
    /**
     * 根据用户ID获取最新的体检记录
     */
    List<HealthCheck> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 获取指定用户的最新体检记录
     */
    HealthCheck findFirstByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据用户ID查找体检记录，按报告时间排序
     */
    @Query("SELECT h FROM HealthCheck h WHERE h.userId = :userId ORDER BY h.reportTime ASC")
    List<HealthCheck> findByUserIdOrderByReportTimeAsc(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查找体检记录，按报告时间降序排序
     */
    @Query("SELECT h FROM HealthCheck h WHERE h.userId = :userId ORDER BY h.reportTime DESC")
    List<HealthCheck> findByUserIdOrderByReportTimeDesc(@Param("userId") Long userId);

    /**
     * 查询所有未进行AI分析的体检记录
     */
    List<HealthCheck> findByAiAnalyzedFalse();
}

