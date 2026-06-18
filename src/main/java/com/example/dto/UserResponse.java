package com.example.dto;

import com.example.entity.DiseaseType;
import com.example.entity.UserRole;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 用户响应DTO（不包含敏感信息如密码）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String crmId;
    private String username;
    private String email;
    private String mobile;
    private UserRole role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<DiseaseType> diseaseTypes;
    @JsonSerialize(contentUsing = ToStringSerializer.class)
    private Set<Long> advisorIds;
}

