package com.example.entity;

import com.example.config.SnowflakeIdGenerator;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 健康体检结果实体类
 */
@Data
@Entity
@Table(name = "health_check", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_report_time", columnList = "report_time"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class HealthCheck {
    
    /**
     * 主键（雪花ID）
     */
    @Id
    private Long id = SnowflakeIdGenerator.nextIdStatic();
    
    /**
     * 用户id
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 身高
     */
    @Column(name = "height", length = 200)
    private String height;
    
    /**
     * 体重
     */
    @Column(name = "weight", length = 200)
    private String weight;
    
    /**
     * 身体质量指数
     */
    @Column(name = "bmi", length = 200)
    private String bmi;
    
    /**
     * 收缩压
     */
    @Column(name = "systolic_bp", length = 200)
    private String systolicBp;
    
    /**
     * 舒张压
     */
    @Column(name = "diastolic_bp", length = 200)
    private String diastolicBp;
    
    /**
     * 脉搏
     */
    @Column(name = "pulse", length = 200)
    private String pulse;
    
    /**
     * 白细胞计数
     */
    @Column(name = "wbc", length = 200)
    private String wbc;
    
    /**
     * 红细胞计数
     */
    @Column(name = "rbc", length = 200)
    private String rbc;
    
    /**
     * 血红蛋白
     */
    @Column(name = "hgb", length = 200)
    private String hgb;
    
    /**
     * 血小板计数
     */
    @Column(name = "plt", length = 200)
    private String plt;
    
    /**
     * 红细胞压积
     */
    @Column(name = "hct", length = 200)
    private String hct;
    
    /**
     * 尿蛋白
     */
    @Column(name = "proteinuria", length = 200)
    private String proteinuria;
    
    /**
     * 尿糖
     */
    @Column(name = "glucose_in_urine", length = 200)
    private String glucoseInUrine;
    
    /**
     * 尿潜血
     */
    @Column(name = "occult_blood_urine", length = 200)
    private String occultBloodUrine;
    
    /**
     * 尿酮体
     */
    @Column(name = "ketone_bodies", length = 200)
    private String ketoneBodies;
    
    /**
     * 谷丙转氨酶
     */
    @Column(name = "alt", length = 200)
    private String alt;
    
    /**
     * 谷草转氨酶
     */
    @Column(name = "ast", length = 200)
    private String ast;
    
    /**
     * 总胆红素
     */
    @Column(name = "tbil", length = 200)
    private String tbil;
    
    /**
     * 白蛋白
     */
    @Column(name = "alb", length = 200)
    private String alb;
    
    /**
     * 总蛋白
     */
    @Column(name = "tp", length = 200)
    private String tp;
    
    /**
     * 血肌酐
     */
    @Column(name = "crea", length = 200)
    private String crea;
    
    /**
     * 尿素氮
     */
    @Column(name = "bun", length = 200)
    private String bun;
    
    /**
     * 尿酸
     */
    @Column(name = "ua", length = 200)
    private String ua;
    
    /**
     * 总胆固醇
     */
    @Column(name = "tc", length = 200)
    private String tc;
    
    /**
     * 甘油三酯
     */
    @Column(name = "tg", length = 200)
    private String tg;
    
    /**
     * 高密度脂蛋白
     */
    @Column(name = "hdl_c", length = 200)
    private String hdlC;
    
    /**
     * 低密度脂蛋白
     */
    @Column(name = "ldl_c", length = 200)
    private String ldlC;
    
    /**
     * 空腹血糖
     */
    @Column(name = "fpg", length = 200)
    private String fpg;
    
    /**
     * 糖化血红蛋白
     */
    @Column(name = "hba1c", length = 200)
    private String hba1c;
    
    /**
     * 心电图结果描述
     */
    @Column(name = "ecg", columnDefinition = "TEXT")
    private String ecg;
    
    /**
     * 甲状腺超声描述
     */
    @Column(name = "thyroid_us", columnDefinition = "TEXT")
    private String thyroidUs;
    
    /**
     * 腹部超声描述
     */
    @Column(name = "abdomen_us", columnDefinition = "TEXT")
    private String abdomenUs;
    
    /**
     * 心脏超声描述
     */
    @Column(name = "echo", columnDefinition = "TEXT")
    private String echo;
    
    /**
     * 颈动脉超声描述
     */
    @Column(name = "carotid_us", columnDefinition = "TEXT")
    private String carotidUs;
    
    /**
     * 胸部CT描述
     */
    @Column(name = "chest_ct", columnDefinition = "TEXT")
    private String chestCt;
    
    /**
     * 甲胎蛋白
     */
    @Column(name = "afp", length = 200)
    private String afp;
    
    /**
     * 癌胚抗原
     */
    @Column(name = "cea", length = 200)
    private String cea;
    
    /**
     * 前列腺特异抗原
     */
    @Column(name = "psa", length = 200)
    private String psa;
    
    /**
     * CA125结果
     */
    @Column(name = "ca125", length = 200)
    private String ca125;
    
    /**
     * CA19-9
     */
    @Column(name = "ca19_9", length = 200)
    private String ca199;
    
    /**
     * 宫颈TCT检测结果
     */
    @Column(name = "tct", length = 200)
    private String tct;
    
    /**
     * HPV检测结果
     */
    @Column(name = "hpv", length = 200)
    private String hpv;
    
    /**
     * 甲状腺素
     */
    @Column(name = "t4", length = 200)
    private String t4;
    
    /**
     * 游离甲状腺素
     */
    @Column(name = "ft4", length = 200)
    private String ft4;
    
    /**
     * 三碘甲状腺原氨酸
     */
    @Column(name = "t3", length = 200)
    private String t3;
    
    /**
     * 游离三碘甲状腺原氨酸
     */
    @Column(name = "ft3", length = 200)
    private String ft3;
    
    /**
     * 促甲状腺激素
     */
    @Column(name = "tsh", length = 200)
    private String tsh;
    
    /**
     * 甲状腺过氧化物酶抗体
     */
    @Column(name = "tpo_ab", length = 200)
    private String tpoAb;
    
    /**
     * 甲状腺球蛋白抗体
     */
    @Column(name = "tg_ab", length = 200)
    private String tgAb;
    
    /**
     * 血同型半胱氨酸
     */
    @Column(name = "hcy", length = 200)
    private String hcy;
    
    /**
     * D-二聚体
     */
    @Column(name = "ddm", length = 200)
    private String ddm;
    
    /**
     * 脂蛋白a
     */
    @Column(name = "lpa", length = 200)
    private String lpa;
    
    /**
     * 乙肝表面抗原
     */
    @Column(name = "hbs_ag", length = 200)
    private String hbsAg;
    
    /**
     * 乙肝表面抗体
     */
    @Column(name = "hbs_ab", length = 200)
    private String hbsAb;
    
    /**
     * 乙肝e抗原
     */
    @Column(name = "hbe_ag", length = 200)
    private String hbeAg;
    
    /**
     * 乙肝e抗体
     */
    @Column(name = "hbe_ab", length = 200)
    private String hbeAb;
    
    /**
     * 乙肝核心抗体
     */
    @Column(name = "hbc_ab", length = 200)
    private String hbcAb;
    
    /**
     * 丙肝抗体
     */
    @Column(name = "hcv_ab", length = 200)
    private String hcvAb;
    
    /**
     * 艾滋病抗体
     */
    @Column(name = "hiv_ab", length = 200)
    private String hivAb;
    
    /**
     * 梅毒抗体
     */
    @Column(name = "tp_ab", length = 200)
    private String tpAb;
    
    /**
     * 免疫球蛋白A
     */
    @Column(name = "iga", length = 200)
    private String iga;
    
    /**
     * 免疫球蛋白G
     */
    @Column(name = "igg", length = 200)
    private String igg;
    
    /**
     * 免疫球蛋白M
     */
    @Column(name = "igm", length = 200)
    private String igm;
    
    /**
     * 补体C3
     */
    @Column(name = "c3", length = 200)
    private String c3;
    
    /**
     * 补体C4
     */
    @Column(name = "c4", length = 200)
    private String c4;
    
    /**
     * C反应蛋白
     */
    @Column(name = "crp", length = 200)
    private String crp;
    
    /**
     * 红细胞沉降率
     */
    @Column(name = "esr", length = 200)
    private String esr;
    
    /**
     * 降钙素原
     */
    @Column(name = "pct", length = 200)
    private String pct;
    
    /**
     * 抗链球菌溶血素O
     */
    @Column(name = "aso", length = 200)
    private String aso;
    
    /**
     * 铁蛋白
     */
    @Column(name = "fer", length = 200)
    private String fer;
    
    /**
     * 体检报告日期
     */
    @Column(name = "report_time", length = 200)
    private String reportTime;
    
    /**
     * 是否已进行AI分析（false-否，true-是）
     */
    @Column(name = "ai_analyzed", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean aiAnalyzed = false;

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

