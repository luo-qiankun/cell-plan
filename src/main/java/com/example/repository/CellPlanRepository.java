package com.example.repository;

import com.example.entity.CellPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 细胞方案数据访问接口
 */
@Repository
public interface CellPlanRepository extends JpaRepository<CellPlan, Long> {
    
    /**
     * 根据用户ID查找细胞方案
     */
    List<CellPlan> findByUserId(Long userId);
    
    /**
     * 根据用户ID分页查找细胞方案
     */
    Page<CellPlan> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和方案开具时间查找细胞方案
     */
    List<CellPlan> findByUserIdAndPrescriptionTime(Long userId, LocalDateTime prescriptionTime);
    
    /**
     * 根据创建时间范围查找细胞方案
     */
    List<CellPlan> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据创建时间范围分页查找细胞方案
     */
    Page<CellPlan> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 根据用户ID和创建时间范围查找细胞方案
     */
    @Query("SELECT c FROM CellPlan c WHERE " +
           "c.userId = :userId AND " +
           "(:startTime IS NULL OR c.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR c.createdAt <= :endTime)")
    Page<CellPlan> findByUserIdAndDateRange(@Param("userId") Long userId,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime,
                                            Pageable pageable);
    
    /**
     * 根据用户ID获取最新的细胞方案
     */
    List<CellPlan> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 获取指定用户的最新细胞方案
     */
    CellPlan findFirstByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据用户ID查找细胞方案，按方案开具时间排序
     */
    @Query("SELECT c FROM CellPlan c WHERE c.userId = :userId ORDER BY c.prescriptionTime ASC")
    List<CellPlan> findByUserIdOrderByPrescriptionTimeAsc(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查找细胞方案，按方案开具时间降序排序
     */
    @Query("SELECT c FROM CellPlan c WHERE c.userId = :userId ORDER BY c.prescriptionTime DESC")
    List<CellPlan> findByUserIdOrderByPrescriptionTimeDesc(@Param("userId") Long userId);
    
    /**
     * 根据需求清单ID查找细胞方案
     */
    java.util.Optional<CellPlan> findByRequirementListId(String requirementListId);
}

