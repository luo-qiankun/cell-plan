package com.example.entity;

import com.example.config.SnowflakeIdGenerator;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户身体趋势AI分析结果实体类
 */
@Data
@Entity
@Table(name = "user_body_trend_analysis", indexes = {
    @Index(name = "idx_ubta_user_id", columnList = "user_id")
})
public class UserBodyTrendAnalysis {

    /**
     * 主键（雪花ID）
     */
    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id = SnowflakeIdGenerator.nextIdStatic();

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * AI分析结果（Markdown/长文本）
     */
    @Column(name = "analysis_result", columnDefinition = "LONGTEXT", nullable = false)
    private String analysisResult;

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
