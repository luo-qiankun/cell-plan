package com.example.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 创建健康体检结果请求DTO
 */
@Data
public class HealthCheckCreateRequest {
    
    /**
     * 用户id（必填）
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 身高
     */
    @Size(max = 200, message = "身高长度不能超过200个字符")
    private String height;
    
    /**
     * 体重
     */
    @Size(max = 200, message = "体重长度不能超过200个字符")
    private String weight;
    
    /**
     * 身体质量指数
     */
    @Size(max = 200, message = "BMI长度不能超过200个字符")
    private String bmi;
    
    /**
     * 收缩压
     */
    @Size(max = 200, message = "收缩压长度不能超过200个字符")
    private String systolicBp;
    
    /**
     * 舒张压
     */
    @Size(max = 200, message = "舒张压长度不能超过200个字符")
    private String diastolicBp;
    
    /**
     * 脉搏
     */
    @Size(max = 200, message = "脉搏长度不能超过200个字符")
    private String pulse;
    
    /**
     * 白细胞计数
     */
    @Size(max = 200, message = "白细胞计数长度不能超过200个字符")
    private String wbc;
    
    /**
     * 红细胞计数
     */
    @Size(max = 200, message = "红细胞计数长度不能超过200个字符")
    private String rbc;
    
    /**
     * 血红蛋白
     */
    @Size(max = 200, message = "血红蛋白长度不能超过200个字符")
    private String hgb;
    
    /**
     * 血小板计数
     */
    @Size(max = 200, message = "血小板计数长度不能超过200个字符")
    private String plt;
    
    /**
     * 红细胞压积
     */
    @Size(max = 200, message = "红细胞压积长度不能超过200个字符")
    private String hct;
    
    /**
     * 尿蛋白
     */
    @Size(max = 200, message = "尿蛋白长度不能超过200个字符")
    private String proteinuria;
    
    /**
     * 尿糖
     */
    @Size(max = 200, message = "尿糖长度不能超过200个字符")
    private String glucoseInUrine;
    
    /**
     * 尿潜血
     */
    @Size(max = 200, message = "尿潜血长度不能超过200个字符")
    private String occultBloodUrine;
    
    /**
     * 尿酮体
     */
    @Size(max = 200, message = "尿酮体长度不能超过200个字符")
    private String ketoneBodies;
    
    /**
     * 谷丙转氨酶
     */
    @Size(max = 200, message = "谷丙转氨酶长度不能超过200个字符")
    private String alt;
    
    /**
     * 谷草转氨酶
     */
    @Size(max = 200, message = "谷草转氨酶长度不能超过200个字符")
    private String ast;
    
    /**
     * 总胆红素
     */
    @Size(max = 200, message = "总胆红素长度不能超过200个字符")
    private String tbil;
    
    /**
     * 白蛋白
     */
    @Size(max = 200, message = "白蛋白长度不能超过200个字符")
    private String alb;
    
    /**
     * 总蛋白
     */
    @Size(max = 200, message = "总蛋白长度不能超过200个字符")
    private String tp;
    
    /**
     * 血肌酐
     */
    @Size(max = 200, message = "血肌酐长度不能超过200个字符")
    private String crea;
    
    /**
     * 尿素氮
     */
    @Size(max = 200, message = "尿素氮长度不能超过200个字符")
    private String bun;
    
    /**
     * 尿酸
     */
    @Size(max = 200, message = "尿酸长度不能超过200个字符")
    private String ua;
    
    /**
     * 总胆固醇
     */
    @Size(max = 200, message = "总胆固醇长度不能超过200个字符")
    private String tc;
    
    /**
     * 甘油三酯
     */
    @Size(max = 200, message = "甘油三酯长度不能超过200个字符")
    private String tg;
    
    /**
     * 高密度脂蛋白
     */
    @Size(max = 200, message = "高密度脂蛋白长度不能超过200个字符")
    private String hdlC;
    
    /**
     * 低密度脂蛋白
     */
    @Size(max = 200, message = "低密度脂蛋白长度不能超过200个字符")
    private String ldlC;
    
    /**
     * 空腹血糖
     */
    @Size(max = 200, message = "空腹血糖长度不能超过200个字符")
    private String fpg;
    
    /**
     * 糖化血红蛋白
     */
    @Size(max = 200, message = "糖化血红蛋白长度不能超过200个字符")
    private String hba1c;
    
    /**
     * 心电图结果描述
     */
    private String ecg;
    
    /**
     * 甲状腺超声描述
     */
    private String thyroidUs;
    
    /**
     * 腹部超声描述
     */
    private String abdomenUs;
    
    /**
     * 心脏超声描述
     */
    private String echo;
    
    /**
     * 颈动脉超声描述
     */
    private String carotidUs;
    
    /**
     * 胸部CT描述
     */
    private String chestCt;
    
    /**
     * 甲胎蛋白
     */
    @Size(max = 200, message = "甲胎蛋白长度不能超过200个字符")
    private String afp;
    
    /**
     * 癌胚抗原
     */
    @Size(max = 200, message = "癌胚抗原长度不能超过200个字符")
    private String cea;
    
    /**
     * 前列腺特异抗原
     */
    @Size(max = 200, message = "前列腺特异抗原长度不能超过200个字符")
    private String psa;
    
    /**
     * CA125结果
     */
    @Size(max = 200, message = "CA125长度不能超过200个字符")
    private String ca125;
    
    /**
     * CA19-9
     */
    @Size(max = 200, message = "CA19-9长度不能超过200个字符")
    private String ca199;
    
    /**
     * 宫颈TCT检测结果
     */
    @Size(max = 200, message = "宫颈TCT检测结果长度不能超过200个字符")
    private String tct;
    
    /**
     * HPV检测结果
     */
    @Size(max = 200, message = "HPV检测结果长度不能超过200个字符")
    private String hpv;
    
    /**
     * 甲状腺素
     */
    @Size(max = 200, message = "甲状腺素长度不能超过200个字符")
    private String t4;
    
    /**
     * 游离甲状腺素
     */
    @Size(max = 200, message = "游离甲状腺素长度不能超过200个字符")
    private String ft4;
    
    /**
     * 三碘甲状腺原氨酸
     */
    @Size(max = 200, message = "三碘甲状腺原氨酸长度不能超过200个字符")
    private String t3;
    
    /**
     * 游离三碘甲状腺原氨酸
     */
    @Size(max = 200, message = "游离三碘甲状腺原氨酸长度不能超过200个字符")
    private String ft3;
    
    /**
     * 促甲状腺激素
     */
    @Size(max = 200, message = "促甲状腺激素长度不能超过200个字符")
    private String tsh;
    
    /**
     * 甲状腺过氧化物酶抗体
     */
    @Size(max = 200, message = "甲状腺过氧化物酶抗体长度不能超过200个字符")
    private String tpoAb;
    
    /**
     * 甲状腺球蛋白抗体
     */
    @Size(max = 200, message = "甲状腺球蛋白抗体长度不能超过200个字符")
    private String tgAb;
    
    /**
     * 血同型半胱氨酸
     */
    @Size(max = 200, message = "血同型半胱氨酸长度不能超过200个字符")
    private String hcy;
    
    /**
     * D-二聚体
     */
    @Size(max = 200, message = "D-二聚体长度不能超过200个字符")
    private String ddm;
    
    /**
     * 脂蛋白a
     */
    @Size(max = 200, message = "脂蛋白a长度不能超过200个字符")
    private String lpa;
    
    /**
     * 乙肝表面抗原
     */
    @Size(max = 200, message = "乙肝表面抗原长度不能超过200个字符")
    private String hbsAg;
    
    /**
     * 乙肝表面抗体
     */
    @Size(max = 200, message = "乙肝表面抗体长度不能超过200个字符")
    private String hbsAb;
    
    /**
     * 乙肝e抗原
     */
    @Size(max = 200, message = "乙肝e抗原长度不能超过200个字符")
    private String hbeAg;
    
    /**
     * 乙肝e抗体
     */
    @Size(max = 200, message = "乙肝e抗体长度不能超过200个字符")
    private String hbeAb;
    
    /**
     * 乙肝核心抗体
     */
    @Size(max = 200, message = "乙肝核心抗体长度不能超过200个字符")
    private String hbcAb;
    
    /**
     * 丙肝抗体
     */
    @Size(max = 200, message = "丙肝抗体长度不能超过200个字符")
    private String hcvAb;
    
    /**
     * 艾滋病抗体
     */
    @Size(max = 200, message = "艾滋病抗体长度不能超过200个字符")
    private String hivAb;
    
    /**
     * 梅毒抗体
     */
    @Size(max = 200, message = "梅毒抗体长度不能超过200个字符")
    private String tpAb;
    
    /**
     * 免疫球蛋白A
     */
    @Size(max = 200, message = "免疫球蛋白A长度不能超过200个字符")
    private String iga;
    
    /**
     * 免疫球蛋白G
     */
    @Size(max = 200, message = "免疫球蛋白G长度不能超过200个字符")
    private String igg;
    
    /**
     * 免疫球蛋白M
     */
    @Size(max = 200, message = "免疫球蛋白M长度不能超过200个字符")
    private String igm;
    
    /**
     * 补体C3
     */
    @Size(max = 200, message = "补体C3长度不能超过200个字符")
    private String c3;
    
    /**
     * 补体C4
     */
    @Size(max = 200, message = "补体C4长度不能超过200个字符")
    private String c4;
    
    /**
     * C反应蛋白
     */
    @Size(max = 200, message = "C反应蛋白长度不能超过200个字符")
    private String crp;
    
    /**
     * 红细胞沉降率
     */
    @Size(max = 200, message = "红细胞沉降率长度不能超过200个字符")
    private String esr;
    
    /**
     * 降钙素原
     */
    @Size(max = 200, message = "降钙素原长度不能超过200个字符")
    private String pct;
    
    /**
     * 抗链球菌溶血素O
     */
    @Size(max = 200, message = "抗链球菌溶血素O长度不能超过200个字符")
    private String aso;
    
    /**
     * 铁蛋白
     */
    @Size(max = 200, message = "铁蛋白长度不能超过200个字符")
    private String fer;
    
    /**
     * 体检报告日期
     */
    @Size(max = 200, message = "体检报告日期长度不能超过200个字符")
    private String reportTime;
}

