package com.example.service;

import com.example.dto.HealthCheckCreateRequest;
import com.example.dto.HealthCheckResponse;
import com.example.dto.HealthCheckUpdateRequest;
import com.example.entity.HealthCheck;
import com.example.repository.HealthCheckRepository;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 健康体检结果服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckService {
    
    private final HealthCheckRepository healthCheckRepository;
    private final UserRepository userRepository;
    
    /**
     * 创建健康体检记录
     */
    @Transactional
    public HealthCheckResponse createHealthCheck(HealthCheckCreateRequest request) {
        // 验证用户是否存在
        if (!userRepository.existsById(request.getUserId())) {
            throw new IllegalArgumentException("用户不存在，ID: " + request.getUserId());
        }
        
        HealthCheck healthCheck = new HealthCheck();
        healthCheck.setUserId(request.getUserId());
        healthCheck.setHeight(request.getHeight());
        healthCheck.setWeight(request.getWeight());
        healthCheck.setBmi(request.getBmi());
        healthCheck.setSystolicBp(request.getSystolicBp());
        healthCheck.setDiastolicBp(request.getDiastolicBp());
        healthCheck.setPulse(request.getPulse());
        healthCheck.setWbc(request.getWbc());
        healthCheck.setRbc(request.getRbc());
        healthCheck.setHgb(request.getHgb());
        healthCheck.setPlt(request.getPlt());
        healthCheck.setHct(request.getHct());
        healthCheck.setProteinuria(request.getProteinuria());
        healthCheck.setGlucoseInUrine(request.getGlucoseInUrine());
        healthCheck.setOccultBloodUrine(request.getOccultBloodUrine());
        healthCheck.setKetoneBodies(request.getKetoneBodies());
        healthCheck.setAlt(request.getAlt());
        healthCheck.setAst(request.getAst());
        healthCheck.setTbil(request.getTbil());
        healthCheck.setAlb(request.getAlb());
        healthCheck.setTp(request.getTp());
        healthCheck.setCrea(request.getCrea());
        healthCheck.setBun(request.getBun());
        healthCheck.setUa(request.getUa());
        healthCheck.setTc(request.getTc());
        healthCheck.setTg(request.getTg());
        healthCheck.setHdlC(request.getHdlC());
        healthCheck.setLdlC(request.getLdlC());
        healthCheck.setFpg(request.getFpg());
        healthCheck.setHba1c(request.getHba1c());
        healthCheck.setEcg(request.getEcg());
        healthCheck.setThyroidUs(request.getThyroidUs());
        healthCheck.setAbdomenUs(request.getAbdomenUs());
        healthCheck.setEcho(request.getEcho());
        healthCheck.setCarotidUs(request.getCarotidUs());
        healthCheck.setChestCt(request.getChestCt());
        healthCheck.setAfp(request.getAfp());
        healthCheck.setCea(request.getCea());
        healthCheck.setPsa(request.getPsa());
        healthCheck.setCa125(request.getCa125());
        healthCheck.setCa199(request.getCa199());
        healthCheck.setTct(request.getTct());
        healthCheck.setHpv(request.getHpv());
        healthCheck.setT4(request.getT4());
        healthCheck.setFt4(request.getFt4());
        healthCheck.setT3(request.getT3());
        healthCheck.setFt3(request.getFt3());
        healthCheck.setTsh(request.getTsh());
        healthCheck.setTpoAb(request.getTpoAb());
        healthCheck.setTgAb(request.getTgAb());
        healthCheck.setHcy(request.getHcy());
        healthCheck.setDdm(request.getDdm());
        healthCheck.setLpa(request.getLpa());
        healthCheck.setHbsAg(request.getHbsAg());
        healthCheck.setHbsAb(request.getHbsAb());
        healthCheck.setHbeAg(request.getHbeAg());
        healthCheck.setHbeAb(request.getHbeAb());
        healthCheck.setHbcAb(request.getHbcAb());
        healthCheck.setHcvAb(request.getHcvAb());
        healthCheck.setHivAb(request.getHivAb());
        healthCheck.setTpAb(request.getTpAb());
        healthCheck.setIga(request.getIga());
        healthCheck.setIgg(request.getIgg());
        healthCheck.setIgm(request.getIgm());
        healthCheck.setC3(request.getC3());
        healthCheck.setC4(request.getC4());
        healthCheck.setCrp(request.getCrp());
        healthCheck.setEsr(request.getEsr());
        healthCheck.setPct(request.getPct());
        healthCheck.setAso(request.getAso());
        healthCheck.setFer(request.getFer());
        healthCheck.setReportTime(request.getReportTime());
        
        HealthCheck savedHealthCheck = healthCheckRepository.save(healthCheck);
        log.info("创建健康体检记录成功，ID: {}, 用户ID: {}", savedHealthCheck.getId(), savedHealthCheck.getUserId());
        
        return convertToResponse(savedHealthCheck);
    }
    
    /**
     * 根据ID获取健康体检记录
     */
    public Optional<HealthCheckResponse> getHealthCheckById(Long id) {
        return healthCheckRepository.findById(id)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据用户ID获取健康体检记录列表
     */
    public List<HealthCheckResponse> getHealthChecksByUserId(Long userId) {
        return healthCheckRepository.findByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据用户ID获取健康体检记录列表，按报告时间排序
     */
    public List<HealthCheckResponse> getHealthChecksByUserIdOrderByReportTime(Long userId) {
        return healthCheckRepository.findByUserIdOrderByReportTimeAsc(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据用户ID分页获取健康体检记录
     */
    public Page<HealthCheckResponse> getHealthChecksByUserId(Long userId, Pageable pageable) {
        return healthCheckRepository.findByUserId(userId, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 分页获取所有健康体检记录
     */
    public Page<HealthCheckResponse> getAllHealthChecks(Pageable pageable) {
        return healthCheckRepository.findAll(pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据时间范围搜索健康体检记录
     */
    public Page<HealthCheckResponse> searchHealthChecksByDateRange(LocalDateTime startTime,
                                                                   LocalDateTime endTime,
                                                                   Pageable pageable) {
        return healthCheckRepository.findByCreatedAtBetween(startTime, endTime, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据用户ID和时间范围搜索健康体检记录
     */
    public Page<HealthCheckResponse> searchHealthChecks(Long userId,
                                                       LocalDateTime startTime,
                                                       LocalDateTime endTime,
                                                       Pageable pageable) {
        return healthCheckRepository.findByUserIdAndDateRange(userId, startTime, endTime, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 获取指定用户的最新体检记录
     */
    public Optional<HealthCheckResponse> getLatestHealthCheckByUserId(Long userId) {
        return Optional.ofNullable(healthCheckRepository.findFirstByUserIdOrderByCreatedAtDesc(userId))
                .map(this::convertToResponse);
    }
    
    /**
     * 获取指定用户的最新10条体检记录
     */
    public List<HealthCheckResponse> getLatestHealthChecksByUserId(Long userId) {
        return healthCheckRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 更新健康体检记录
     */
    @Transactional
    public HealthCheckResponse updateHealthCheck(Long id, HealthCheckUpdateRequest request) {
        HealthCheck healthCheck = healthCheckRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("健康体检记录不存在，ID: " + id));
        
        // 更新字段（只更新非空字段）
        if (request.getHeight() != null) {
            healthCheck.setHeight(request.getHeight());
        }
        if (request.getWeight() != null) {
            healthCheck.setWeight(request.getWeight());
        }
        if (request.getBmi() != null) {
            healthCheck.setBmi(request.getBmi());
        }
        if (request.getSystolicBp() != null) {
            healthCheck.setSystolicBp(request.getSystolicBp());
        }
        if (request.getDiastolicBp() != null) {
            healthCheck.setDiastolicBp(request.getDiastolicBp());
        }
        if (request.getPulse() != null) {
            healthCheck.setPulse(request.getPulse());
        }
        if (request.getWbc() != null) {
            healthCheck.setWbc(request.getWbc());
        }
        if (request.getRbc() != null) {
            healthCheck.setRbc(request.getRbc());
        }
        if (request.getHgb() != null) {
            healthCheck.setHgb(request.getHgb());
        }
        if (request.getPlt() != null) {
            healthCheck.setPlt(request.getPlt());
        }
        if (request.getHct() != null) {
            healthCheck.setHct(request.getHct());
        }
        if (request.getProteinuria() != null) {
            healthCheck.setProteinuria(request.getProteinuria());
        }
        if (request.getGlucoseInUrine() != null) {
            healthCheck.setGlucoseInUrine(request.getGlucoseInUrine());
        }
        if (request.getOccultBloodUrine() != null) {
            healthCheck.setOccultBloodUrine(request.getOccultBloodUrine());
        }
        if (request.getKetoneBodies() != null) {
            healthCheck.setKetoneBodies(request.getKetoneBodies());
        }
        if (request.getAlt() != null) {
            healthCheck.setAlt(request.getAlt());
        }
        if (request.getAst() != null) {
            healthCheck.setAst(request.getAst());
        }
        if (request.getTbil() != null) {
            healthCheck.setTbil(request.getTbil());
        }
        if (request.getAlb() != null) {
            healthCheck.setAlb(request.getAlb());
        }
        if (request.getTp() != null) {
            healthCheck.setTp(request.getTp());
        }
        if (request.getCrea() != null) {
            healthCheck.setCrea(request.getCrea());
        }
        if (request.getBun() != null) {
            healthCheck.setBun(request.getBun());
        }
        if (request.getUa() != null) {
            healthCheck.setUa(request.getUa());
        }
        if (request.getTc() != null) {
            healthCheck.setTc(request.getTc());
        }
        if (request.getTg() != null) {
            healthCheck.setTg(request.getTg());
        }
        if (request.getHdlC() != null) {
            healthCheck.setHdlC(request.getHdlC());
        }
        if (request.getLdlC() != null) {
            healthCheck.setLdlC(request.getLdlC());
        }
        if (request.getFpg() != null) {
            healthCheck.setFpg(request.getFpg());
        }
        if (request.getHba1c() != null) {
            healthCheck.setHba1c(request.getHba1c());
        }
        if (request.getEcg() != null) {
            healthCheck.setEcg(request.getEcg());
        }
        if (request.getThyroidUs() != null) {
            healthCheck.setThyroidUs(request.getThyroidUs());
        }
        if (request.getAbdomenUs() != null) {
            healthCheck.setAbdomenUs(request.getAbdomenUs());
        }
        if (request.getEcho() != null) {
            healthCheck.setEcho(request.getEcho());
        }
        if (request.getCarotidUs() != null) {
            healthCheck.setCarotidUs(request.getCarotidUs());
        }
        if (request.getChestCt() != null) {
            healthCheck.setChestCt(request.getChestCt());
        }
        if (request.getAfp() != null) {
            healthCheck.setAfp(request.getAfp());
        }
        if (request.getCea() != null) {
            healthCheck.setCea(request.getCea());
        }
        if (request.getPsa() != null) {
            healthCheck.setPsa(request.getPsa());
        }
        if (request.getCa125() != null) {
            healthCheck.setCa125(request.getCa125());
        }
        if (request.getCa199() != null) {
            healthCheck.setCa199(request.getCa199());
        }
        if (request.getTct() != null) {
            healthCheck.setTct(request.getTct());
        }
        if (request.getHpv() != null) {
            healthCheck.setHpv(request.getHpv());
        }
        if (request.getT4() != null) {
            healthCheck.setT4(request.getT4());
        }
        if (request.getFt4() != null) {
            healthCheck.setFt4(request.getFt4());
        }
        if (request.getT3() != null) {
            healthCheck.setT3(request.getT3());
        }
        if (request.getFt3() != null) {
            healthCheck.setFt3(request.getFt3());
        }
        if (request.getTsh() != null) {
            healthCheck.setTsh(request.getTsh());
        }
        if (request.getTpoAb() != null) {
            healthCheck.setTpoAb(request.getTpoAb());
        }
        if (request.getTgAb() != null) {
            healthCheck.setTgAb(request.getTgAb());
        }
        if (request.getHcy() != null) {
            healthCheck.setHcy(request.getHcy());
        }
        if (request.getDdm() != null) {
            healthCheck.setDdm(request.getDdm());
        }
        if (request.getLpa() != null) {
            healthCheck.setLpa(request.getLpa());
        }
        if (request.getHbsAg() != null) {
            healthCheck.setHbsAg(request.getHbsAg());
        }
        if (request.getHbsAb() != null) {
            healthCheck.setHbsAb(request.getHbsAb());
        }
        if (request.getHbeAg() != null) {
            healthCheck.setHbeAg(request.getHbeAg());
        }
        if (request.getHbeAb() != null) {
            healthCheck.setHbeAb(request.getHbeAb());
        }
        if (request.getHbcAb() != null) {
            healthCheck.setHbcAb(request.getHbcAb());
        }
        if (request.getHcvAb() != null) {
            healthCheck.setHcvAb(request.getHcvAb());
        }
        if (request.getHivAb() != null) {
            healthCheck.setHivAb(request.getHivAb());
        }
        if (request.getTpAb() != null) {
            healthCheck.setTpAb(request.getTpAb());
        }
        if (request.getIga() != null) {
            healthCheck.setIga(request.getIga());
        }
        if (request.getIgg() != null) {
            healthCheck.setIgg(request.getIgg());
        }
        if (request.getIgm() != null) {
            healthCheck.setIgm(request.getIgm());
        }
        if (request.getC3() != null) {
            healthCheck.setC3(request.getC3());
        }
        if (request.getC4() != null) {
            healthCheck.setC4(request.getC4());
        }
        if (request.getCrp() != null) {
            healthCheck.setCrp(request.getCrp());
        }
        if (request.getEsr() != null) {
            healthCheck.setEsr(request.getEsr());
        }
        if (request.getPct() != null) {
            healthCheck.setPct(request.getPct());
        }
        if (request.getAso() != null) {
            healthCheck.setAso(request.getAso());
        }
        if (request.getFer() != null) {
            healthCheck.setFer(request.getFer());
        }
        if (request.getReportTime() != null) {
            healthCheck.setReportTime(request.getReportTime());
        }
        
        HealthCheck updatedHealthCheck = healthCheckRepository.save(healthCheck);
        log.info("更新健康体检记录成功，ID: {}", updatedHealthCheck.getId());
        
        return convertToResponse(updatedHealthCheck);
    }
    
    /**
     * 删除健康体检记录
     */
    @Transactional
    public void deleteHealthCheck(Long id) {
        if (!healthCheckRepository.existsById(id)) {
            throw new IllegalArgumentException("健康体检记录不存在，ID: " + id);
        }
        healthCheckRepository.deleteById(id);
        log.info("删除健康体检记录成功，ID: {}", id);
    }
    
    /**
     * 获取健康体检记录总数
     */
    public long getTotalCount() {
        return healthCheckRepository.count();
    }
    
    /**
     * 直接保存健康体检记录实体（用于AI批量导入等内部场景）
     */
    @Transactional
    public HealthCheck saveHealthCheck(HealthCheck healthCheck) {
        if (healthCheck.getUserId() == null) {
            throw new IllegalArgumentException("保存健康体检记录时 userId 不能为空");
        }
        // 可选：校验用户是否存在
        if (!userRepository.existsById(healthCheck.getUserId())) {
            throw new IllegalArgumentException("用户不存在，ID: " + healthCheck.getUserId());
        }
        HealthCheck saved = healthCheckRepository.save(healthCheck);
        log.info("保存健康体检记录成功，ID: {}, 用户ID: {}", saved.getId(), saved.getUserId());
        return saved;
    }
    
    /**
     * 根据用户ID获取健康体检记录总数
     */
    public long getCountByUserId(Long userId) {
        return healthCheckRepository.findByUserId(userId).size();
    }
    
    /**
     * 将HealthCheck实体转换为HealthCheckResponse DTO
     */
    private HealthCheckResponse convertToResponse(HealthCheck healthCheck) {
        return HealthCheckResponse.builder()
                .id(healthCheck.getId())
                .userId(healthCheck.getUserId())
                .height(healthCheck.getHeight())
                .weight(healthCheck.getWeight())
                .bmi(healthCheck.getBmi())
                .systolicBp(healthCheck.getSystolicBp())
                .diastolicBp(healthCheck.getDiastolicBp())
                .pulse(healthCheck.getPulse())
                .wbc(healthCheck.getWbc())
                .rbc(healthCheck.getRbc())
                .hgb(healthCheck.getHgb())
                .plt(healthCheck.getPlt())
                .hct(healthCheck.getHct())
                .proteinuria(healthCheck.getProteinuria())
                .glucoseInUrine(healthCheck.getGlucoseInUrine())
                .occultBloodUrine(healthCheck.getOccultBloodUrine())
                .ketoneBodies(healthCheck.getKetoneBodies())
                .alt(healthCheck.getAlt())
                .ast(healthCheck.getAst())
                .tbil(healthCheck.getTbil())
                .alb(healthCheck.getAlb())
                .tp(healthCheck.getTp())
                .crea(healthCheck.getCrea())
                .bun(healthCheck.getBun())
                .ua(healthCheck.getUa())
                .tc(healthCheck.getTc())
                .tg(healthCheck.getTg())
                .hdlC(healthCheck.getHdlC())
                .ldlC(healthCheck.getLdlC())
                .fpg(healthCheck.getFpg())
                .hba1c(healthCheck.getHba1c())
                .ecg(healthCheck.getEcg())
                .thyroidUs(healthCheck.getThyroidUs())
                .abdomenUs(healthCheck.getAbdomenUs())
                .echo(healthCheck.getEcho())
                .carotidUs(healthCheck.getCarotidUs())
                .chestCt(healthCheck.getChestCt())
                .afp(healthCheck.getAfp())
                .cea(healthCheck.getCea())
                .psa(healthCheck.getPsa())
                .ca125(healthCheck.getCa125())
                .ca199(healthCheck.getCa199())
                .tct(healthCheck.getTct())
                .hpv(healthCheck.getHpv())
                .t4(healthCheck.getT4())
                .ft4(healthCheck.getFt4())
                .t3(healthCheck.getT3())
                .ft3(healthCheck.getFt3())
                .tsh(healthCheck.getTsh())
                .tpoAb(healthCheck.getTpoAb())
                .tgAb(healthCheck.getTgAb())
                .hcy(healthCheck.getHcy())
                .ddm(healthCheck.getDdm())
                .lpa(healthCheck.getLpa())
                .hbsAg(healthCheck.getHbsAg())
                .hbsAb(healthCheck.getHbsAb())
                .hbeAg(healthCheck.getHbeAg())
                .hbeAb(healthCheck.getHbeAb())
                .hbcAb(healthCheck.getHbcAb())
                .hcvAb(healthCheck.getHcvAb())
                .hivAb(healthCheck.getHivAb())
                .tpAb(healthCheck.getTpAb())
                .iga(healthCheck.getIga())
                .igg(healthCheck.getIgg())
                .igm(healthCheck.getIgm())
                .c3(healthCheck.getC3())
                .c4(healthCheck.getC4())
                .crp(healthCheck.getCrp())
                .esr(healthCheck.getEsr())
                .pct(healthCheck.getPct())
                .aso(healthCheck.getAso())
                .fer(healthCheck.getFer())
                .reportTime(healthCheck.getReportTime())
                .createdAt(healthCheck.getCreatedAt())
                .updatedAt(healthCheck.getUpdatedAt())
                .build();
    }
}

