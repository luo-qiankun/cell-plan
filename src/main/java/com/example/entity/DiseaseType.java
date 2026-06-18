package com.example.entity;

/**
 * 疾病类型枚举
 * 可以根据业务需要继续扩展
 */
public enum DiseaseType {
    /**
     * 高血压
     */
    HYPERTENSION("高血压"),

    /**
     * 糖尿病
     */
    DIABETES("糖尿病"),

    /**
     * 冠心病
     */
    CORONARY_HEART_DISEASE("冠心病"),

    /**
     * 高脂血症
     */
    HYPERLIPIDEMIA("高脂血症"),

    /**
     * 肥胖
     */
    OBESITY("肥胖"),

    /**
     * 慢性肾病
     */
    CHRONIC_KIDNEY_DISEASE("慢性肾病"),

    /**
     * 慢性肝病/肝硬化
     */
    CHRONIC_LIVER_DISEASE("慢性肝病/肝硬化"),

    /**
     * 慢性阻塞性肺疾病（COPD）
     */
    CHRONIC_OBSTRUCTIVE_PULMONARY_DISEASE("慢性阻塞性肺疾病"),

    /**
     * 支气管哮喘
     */
    ASTHMA("支气管哮喘"),

    /**
     * 脑卒中/脑梗死/脑出血
     */
    STROKE("脑卒中/脑梗死/脑出血"),

    /**
     * 脂肪肝
     */
    FATTY_LIVER("脂肪肝"),

    /**
     * 痛风
     */
    GOUT("痛风"),

    /**
     * 骨质疏松
     */
    OSTEOPOROSIS("骨质疏松"),

    /**
     * 贫血
     */
    ANEMIA("贫血"),

    /**
     * 乙型肝炎
     */
    HEPATITIS_B("乙型肝炎"),

    /**
     * 丙型肝炎
     */
    HEPATITIS_C("丙型肝炎");

    private final String chineseName;

    DiseaseType(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    // 可以根据需要继续扩展其他疾病类型
}

