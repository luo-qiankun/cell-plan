package com.example.entity;

import com.example.config.SnowflakeIdGenerator;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 细胞方案实体类
 */
@Data
@Entity
@Table(name = "cell_plan", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_prescription_time", columnList = "prescription_time"),
    @Index(name = "idx_created_at", columnList = "created_at")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_requirement_list_id", columnNames = "requirement_list_id")
})
public class CellPlan {
    
    /**
     * 主键（雪花ID）
     */
    @Id
    private Long id = SnowflakeIdGenerator.nextIdStatic();
    
    /**
     * 用户id
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 需求清单id（唯一）
     */
    @Column(name = "requirement_list_id", unique = true)
    private String requirementListId;
    
    /**
     * 方案开具时间
     */
    @Column(name = "prescription_time", nullable = false)
    private LocalDateTime prescriptionTime;
    
    /**
     * 方案详情
     */
    @Column(name = "plan_details", columnDefinition = "TEXT")
    private String planDetails;
    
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

