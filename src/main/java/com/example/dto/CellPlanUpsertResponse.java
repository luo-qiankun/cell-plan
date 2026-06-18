package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 细胞方案创建或更新响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CellPlanUpsertResponse {
    
    /**
     * 是否为更新操作（true-更新，false-创建）
     */
    private boolean isUpdate;
    
    /**
     * 细胞方案数据
     */
    private CellPlanResponse cellPlan;
}

