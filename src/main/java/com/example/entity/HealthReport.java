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
 * 体检报告实体类
 */
@Data
@Entity
@Table(name = "health_reports", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class HealthReport {
    
    @Id
    @JsonSerialize(using = ToStringSerializer.class) // 避免前端JS Number精度丢失
    private Long id = SnowflakeIdGenerator.nextIdStatic();
    
    /**
     * 用户ID（用于数据权限区分）
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 原始文件名
     */
    @Column(name = "original_filename", nullable = false)
    private String originalFilename;
    
    /**
     * 文件ID（AI服务返回的文件ID）
     */
    @Column(name = "file_id", nullable = false)
    private String fileId;
    
    /**
     * 生成的报告文件名（PDF）
     */
    @Column(name = "report_file_name")
    private String reportFileName;
    
    /**
     * 生成的Word文档文件名（DOC）
     */
    @Column(name = "doc_file_name")
    private String docFileName;
    
    /**
     * 姓名
     */
    @Column(name = "name")
    private String name;
    
    /**
     * 性别
     */
    @Column(name = "gender")
    private String gender;
    
    /**
     * 年龄
     */
    @Column(name = "age")
    private String age;
    
    /**
     * 身高
     */
    @Column(name = "height")
    private String height;
    
    /**
     * 体重
     */
    @Column(name = "weight")
    private String weight;
    
    /**
     * 血压
     */
    @Column(name = "blood_pressure")
    private String bloodPressure;
    
    /**
     * 联系方式
     */
    @Column(name = "contact")
    private String contact;
    
    /**
     * 地址
     */
    @Column(name = "address")
    private String address;
    
    /**
     * 检查日期
     */
    @Column(name = "examination_date")
    private String examinationDate;
    
    /**
     * Markdown格式的分析结果
     */
    @Column(name = "markdown_content", columnDefinition = "LONGTEXT")
    private String markdownContent;

    /**
     * 不干预的后果（AI分析返回）
     */
    @Column(name = "non_intervention_consequences", columnDefinition = "LONGTEXT")
    private String nonInterventionConsequences;
    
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
