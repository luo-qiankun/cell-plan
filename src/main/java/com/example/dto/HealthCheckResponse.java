package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 健康体检结果响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthCheckResponse {
    
    private Long id;
    private Long userId;
    private String height;
    private String weight;
    private String bmi;
    private String systolicBp;
    private String diastolicBp;
    private String pulse;
    private String wbc;
    private String rbc;
    private String hgb;
    private String plt;
    private String hct;
    private String proteinuria;
    private String glucoseInUrine;
    private String occultBloodUrine;
    private String ketoneBodies;
    private String alt;
    private String ast;
    private String tbil;
    private String alb;
    private String tp;
    private String crea;
    private String bun;
    private String ua;
    private String tc;
    private String tg;
    private String hdlC;
    private String ldlC;
    private String fpg;
    private String hba1c;
    private String ecg;
    private String thyroidUs;
    private String abdomenUs;
    private String echo;
    private String carotidUs;
    private String chestCt;
    private String afp;
    private String cea;
    private String psa;
    private String ca125;
    private String ca199;
    private String tct;
    private String hpv;
    private String t4;
    private String ft4;
    private String t3;
    private String ft3;
    private String tsh;
    private String tpoAb;
    private String tgAb;
    private String hcy;
    private String ddm;
    private String lpa;
    private String hbsAg;
    private String hbsAb;
    private String hbeAg;
    private String hbeAb;
    private String hbcAb;
    private String hcvAb;
    private String hivAb;
    private String tpAb;
    private String iga;
    private String igg;
    private String igm;
    private String c3;
    private String c4;
    private String crp;
    private String esr;
    private String pct;
    private String aso;
    private String fer;
    private String reportTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

