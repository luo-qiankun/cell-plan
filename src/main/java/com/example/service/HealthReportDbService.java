package com.example.service;

import com.example.dto.AiResponse;
import com.example.entity.HealthReport;
import com.example.repository.HealthReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 体检报告数据库服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthReportDbService {
    
    private final HealthReportRepository healthReportRepository;
    
    /**
     * 保存体检报告到数据库
     */
    @Transactional
    public HealthReport saveHealthReport(Long userId, String originalFilename, String fileId, 
                                       String reportFileName, AiResponse analysisResult) {
        try {
            HealthReport healthReport = new HealthReport();
            healthReport.setUserId(userId);
            healthReport.setOriginalFilename(originalFilename);
            healthReport.setFileId(fileId);
            healthReport.setReportFileName(reportFileName);
            
            // 设置基本信息
            healthReport.setName(analysisResult.getName());
            healthReport.setGender(analysisResult.getGender());
            healthReport.setAge(analysisResult.getAge());
            healthReport.setHeight(analysisResult.getHeight());
            healthReport.setWeight(analysisResult.getWeight());
            healthReport.setBloodPressure(analysisResult.getBloodPressure());
            healthReport.setContact(analysisResult.getContact());
            healthReport.setAddress(analysisResult.getAddress());
            healthReport.setExaminationDate(analysisResult.getExaminationDate());
            
            // 设置分析结果
            healthReport.setMarkdownContent(analysisResult.getMarkdownContent());
            healthReport.setNonInterventionConsequences(analysisResult.getNonInterventionConsequences());
            
            HealthReport savedReport = healthReportRepository.save(healthReport);
            log.info("成功保存体检报告到数据库，ID: {}, 姓名: {}", savedReport.getId(), savedReport.getName());
            return savedReport;
            
        } catch (Exception e) {
            log.error("保存体检报告到数据库失败", e);
            throw new RuntimeException("保存体检报告失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据ID获取体检报告
     */
    public Optional<HealthReport> getHealthReportById(Long id) {
        return healthReportRepository.findById(id);
    }
    
    /**
     * 根据用户ID和ID获取体检报告（用于权限验证）
     */
    public Optional<HealthReport> getHealthReportByIdAndUserId(Long id, Long userId) {
        Optional<HealthReport> reportOpt = healthReportRepository.findById(id);
        if (reportOpt.isPresent() && reportOpt.get().getUserId().equals(userId)) {
            return reportOpt;
        }
        return Optional.empty();
    }
    
    /**
     * 根据文件ID获取体检报告
     */
    public Optional<HealthReport> getHealthReportByFileId(String fileId) {
        return Optional.ofNullable(healthReportRepository.findByFileId(fileId));
    }
    
    /**
     * 根据用户ID获取所有体检报告
     */
    public List<HealthReport> getHealthReportsByUserId(Long userId) {
        return healthReportRepository.findByUserId(userId);
    }
    
    /**
     * 根据用户ID分页获取体检报告
     */
    public Page<HealthReport> getHealthReportsByUserId(Long userId, Pageable pageable) {
        return healthReportRepository.findByUserId(userId, pageable);
    }
    
    /**
     * 分页获取所有体检报告
     */
    public Page<HealthReport> getAllHealthReports(Pageable pageable) {
        return healthReportRepository.findAll(pageable);
    }
    
    /**
     * 根据用户ID和姓名搜索体检报告
     */
    public Page<HealthReport> searchHealthReportsByUserIdAndName(Long userId, String name, Pageable pageable) {
        return healthReportRepository.findByUserIdAndNameContainingIgnoreCase(userId, name, pageable);
    }
    
    /**
     * 根据姓名搜索体检报告
     */
    public Page<HealthReport> searchHealthReportsByName(String name, Pageable pageable) {
        return healthReportRepository.findByNameContainingIgnoreCase(name, pageable);
    }
    
    /**
     * 根据用户ID和时间范围搜索体检报告
     */
    public Page<HealthReport> searchHealthReportsByUserIdAndDateRange(Long userId, LocalDateTime startTime, 
                                                                   LocalDateTime endTime, 
                                                                   Pageable pageable) {
        return healthReportRepository.findByUserIdAndDateRange(userId, startTime, endTime, pageable);
    }
    
    /**
     * 根据时间范围搜索体检报告
     */
    public Page<HealthReport> searchHealthReportsByDateRange(LocalDateTime startTime, 
                                                           LocalDateTime endTime, 
                                                           Pageable pageable) {
        return healthReportRepository.findByCreatedAtBetween(startTime, endTime, pageable);
    }
    
    /**
     * 根据用户ID、姓名和时间范围搜索体检报告
     */
    public Page<HealthReport> searchHealthReportsByUserId(Long userId, String name, LocalDateTime startTime, 
                                                        LocalDateTime endTime, Pageable pageable) {
        return healthReportRepository.findByUserIdAndNameAndDateRange(userId, name, startTime, endTime, pageable);
    }
    
    /**
     * 根据姓名和时间范围搜索体检报告
     */
    public Page<HealthReport> searchHealthReports(String name, LocalDateTime startTime, 
                                                LocalDateTime endTime, Pageable pageable) {
        return healthReportRepository.findByNameAndDateRange(name, startTime, endTime, pageable);
    }
    
    /**
     * 根据用户ID获取最新的体检报告
     */
    public List<HealthReport> getLatestHealthReportsByUserId(Long userId) {
        return healthReportRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * 获取最新的体检报告
     */
    public List<HealthReport> getLatestHealthReports() {
        return healthReportRepository.findTop10ByOrderByCreatedAtDesc();
    }
    
    /**
     * 删除体检报告
     */
    @Transactional
    public void deleteHealthReport(Long id) {
        healthReportRepository.deleteById(id);
        log.info("成功删除体检报告，ID: {}", id);
    }
    
    /**
     * 获取体检报告总数
     */
    public long getTotalCount() {
        return healthReportRepository.count();
    }
    
    /**
     * 更新markdown内容
     */
    @Transactional
    public HealthReport updateMarkdownContent(Long id, String markdownContent) {
        try {
            Optional<HealthReport> reportOpt = healthReportRepository.findById(id);
            if (reportOpt.isPresent()) {
                HealthReport report = reportOpt.get();
                report.setMarkdownContent(markdownContent);
                HealthReport updatedReport = healthReportRepository.save(report);
                log.info("成功更新markdown内容，ID: {}", id);
                return updatedReport;
            } else {
                log.warn("未找到ID为{}的体检报告", id);
                return null;
            }
        } catch (Exception e) {
            log.error("更新markdown内容失败，ID: {}", id, e);
            throw new RuntimeException("更新markdown内容失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 更新PDF文件名
     */
    @Transactional
    public HealthReport updatePdfFileName(Long id, String pdfFileName) {
        try {
            Optional<HealthReport> reportOpt = healthReportRepository.findById(id);
            if (reportOpt.isPresent()) {
                HealthReport report = reportOpt.get();
                report.setReportFileName(pdfFileName);
                HealthReport updatedReport = healthReportRepository.save(report);
                log.info("成功更新PDF文件名，ID: {}, 文件名: {}", id, pdfFileName);
                return updatedReport;
            } else {
                log.warn("未找到ID为{}的体检报告", id);
                return null;
            }
        } catch (Exception e) {
            log.error("更新PDF文件名失败，ID: {}", id, e);
            throw new RuntimeException("更新PDF文件名失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 更新DOC文件名
     */
    @Transactional
    public HealthReport updateDocFileName(Long id, String docFileName) {
        try {
            Optional<HealthReport> reportOpt = healthReportRepository.findById(id);
            if (reportOpt.isPresent()) {
                HealthReport report = reportOpt.get();
                report.setDocFileName(docFileName);
                HealthReport updatedReport = healthReportRepository.save(report);
                log.info("成功更新DOC文件名，ID: {}, 文件名: {}", id, docFileName);
                return updatedReport;
            } else {
                log.warn("未找到ID为{}的体检报告", id);
                return null;
            }
        } catch (Exception e) {
            log.error("更新DOC文件名失败，ID: {}", id, e);
            throw new RuntimeException("更新DOC文件名失败: " + e.getMessage(), e);
        }
    }
}
