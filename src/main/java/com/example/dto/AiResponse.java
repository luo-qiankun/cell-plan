package com.example.dto;

import lombok.Data;

@Data
public class AiResponse {
    // 基本信息
    private String name;
    private String gender;
    private String age;
    private String height;
    private String weight;
    private String bloodPressure;
    private String contact;
    private String address;
    private String examinationDate;
    
    // Markdown格式的分析结果
    private String markdownContent;

    /**
     * 不干预的后果（AI分析返回）
     */
    private String nonInterventionConsequences;
} 