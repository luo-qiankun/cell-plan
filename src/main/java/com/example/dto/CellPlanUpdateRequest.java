package com.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 更新细胞方案请求DTO
 */
@Data
public class CellPlanUpdateRequest {
    
    /**
     * 方案开具时间
     */
    private LocalDateTime prescriptionTime;
    
    /**
     * 方案详情
     */
    private String planDetails;
    
    /**
     * 需求清单id
     */
    private String requirementListId;
}

