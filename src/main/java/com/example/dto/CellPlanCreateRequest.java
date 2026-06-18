package com.example.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 创建细胞方案请求DTO
 */
@Data
public class CellPlanCreateRequest {
    
    /**
     * CRM ID（必填）
     */
    @NotNull(message = "CRM ID不能为空")
    private String crmId;
    
    /**
     * 方案开具时间（必填）
     */
    @NotNull(message = "方案开具时间不能为空")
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

