package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 细胞方案响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CellPlanResponse {
    
    private Long id;
    private Long userId;
    private String requirementListId;
    private LocalDateTime prescriptionTime;
    private String planDetails;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

