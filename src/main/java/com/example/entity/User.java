package com.example.entity;

import com.example.config.SnowflakeIdGenerator;
import lombok.Data;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 用户基础表实体类
 */
@Data
@Entity
@Table(name = "user", indexes = {
    @Index(name = "idx_crm_id", columnList = "crm_id"),
    @Index(name = "idx_username", columnList = "username"),
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_mobile", columnList = "mobile")
})
public class User {
    
    /**
     * 主键（雪花ID）
     */
    @Id
    private Long id = SnowflakeIdGenerator.nextIdStatic();
    
    /**
     * CRM唯一id
     */
    @Column(name = "crm_id", nullable = false, unique = true, length = 100)
    private String crmId;
    
    /**
     * 登录账号
     */
    @Column(name = "username", unique = true, length = 50)
    private String username;
    
    /**
     * 密码（加密后的哈希值）
     */
    @Column(name = "password_hash", length = 60)
    private String passwordHash;

    /**
     * 角色（用于权限控制）
     * 注意：允许 null，用于兼容数据库中已存在但没有 role 字段的记录
     * 使用 UserRoleConverter 自动处理 null 值和无效值
     */
    @Convert(converter = UserRoleConverter.class)
    @Column(name = "role", length = 20)
    private UserRole role;
    
    /**
     * 邮箱（可选）
     */
    @Column(name = "email", unique = true, length = 100)
    private String email;
    
    /**
     * 手机号（可选）
     */
    @Column(name = "mobile", unique = true, length = 20)
    private String mobile;
    
    /**
     * 注册时间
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

    /**
     * 疾病类型标签（一个用户可以有多种疾病类型）
     *
     * 使用中间表 user_disease_type 存储：
     * - user_id: 用户ID
     * - disease_type: 疾病类型（枚举字符串）
     */
    @ElementCollection(targetClass = DiseaseType.class, fetch = FetchType.LAZY)
    @BatchSize(size = 100)
    @CollectionTable(name = "user_disease_type", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "disease_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private Set<DiseaseType> diseaseTypes = new HashSet<>();

    /**
     * 所属顾问ID集合（一个用户可以属于多个顾问）
     *
     * 使用中间表 user_advisor 存储：
     * - user_id: 用户ID
     * - advisor_id: 顾问ID
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @BatchSize(size = 100)
    @CollectionTable(name = "user_advisor", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "advisor_id")
    private Set<Long> advisorIds = new HashSet<>();
}
