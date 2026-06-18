package com.example.config;

import com.example.entity.FileInfo;
import com.example.entity.HealthCheck;
import com.example.entity.UserBodyTrendAnalysis;
import com.example.repository.HealthCheckRepository;
import com.example.repository.UserBodyTrendAnalysisRepository;
import com.example.service.AiService;
import com.example.service.FileProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * 定时任务配置类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTask {
    
    private final FileProcessService fileProcessService;
    private final HealthCheckRepository healthCheckRepository;
    private final UserBodyTrendAnalysisRepository userBodyTrendAnalysisRepository;
    private final AiService aiService;

    // 标记任务是否正在执行
    private volatile boolean isProcessing = false;
    // 标记AI分析任务是否正在执行
    private volatile boolean isAnalyzing = false;

    // 文件处理线程池
    private final ExecutorService fileExecutor = Executors.newFixedThreadPool(4);
    // AI分析线程池
    private final ExecutorService aiExecutor = Executors.newFixedThreadPool(4);
    
    @EventListener(ApplicationReadyEvent.class)
    public void processUnprocessedFilesOnStartup() {
        log.info("应用启动完成，立即处理未处理的文件");
        processUnprocessedFiles();
    }

    /**
     * 启动后每15分钟执行一次，处理未处理的文件
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void processUnprocessedFiles() {
        // 检查上一次任务是否还在执行
        if (isProcessing) {
            log.warn("上一次定时任务还在执行中，本次任务跳过");
            return;
        }
        
        // 设置执行标志
        isProcessing = true;
        
        try {
            log.info("开始执行定时任务：处理未处理的文件");
            
            // 查询未处理的文件，按业务ID分组
            Map<String, List<FileInfo>> groupedFiles = fileProcessService.getUnprocessedFilesGroupedByBusinessId();
            
            if (groupedFiles.isEmpty()) {
                log.info("没有未处理的文件，任务结束");
                return;
            }
            
            // 多线程遍历每个业务ID分组，并发处理文件
            List<CompletableFuture<Void>> fileFutures = new ArrayList<>();
            for (Map.Entry<String, List<FileInfo>> entry : groupedFiles.entrySet()) {
                String businessId = entry.getKey();
                List<FileInfo> files = entry.getValue();

                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        // 调用业务逻辑处理方法（目前为空实现）
                        fileProcessService.processBusinessFiles(businessId, files);
                    } catch (Exception e) {
                        log.error("处理业务ID: {} 的文件时发生错误", businessId, e);
                        // 继续处理下一个业务ID，不中断整个任务
                    }
                }, fileExecutor);
                fileFutures.add(future);
            }
            // 等待所有分组处理完成
            CompletableFuture.allOf(fileFutures.toArray(new CompletableFuture[0])).join();

            log.info("定时任务执行完成，共处理 {} 个业务分组", groupedFiles.size());
            
        } catch (Exception e) {
            log.error("定时任务执行失败", e);
        } finally {
            // 无论成功还是失败，都要重置执行标志
            isProcessing = false;
        }
    }

    /**
     * 每分钟执行一次：查询未进行AI分析的体检记录，按用户ID分组
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void analyzeUnanalyzedHealthChecks() {
        if (isAnalyzing) {
            log.warn("上一次AI分析任务还在执行中，本次任务跳过");
            return;
        }

        isAnalyzing = true;

        try {
            log.info("开始执行定时任务：处理未进行AI分析的体检记录");

            // 查询所有 aiAnalyzed = false 的体检记录
            List<HealthCheck> unanalyzedList = healthCheckRepository.findByAiAnalyzedFalse();

            if (unanalyzedList.isEmpty()) {
                log.info("没有未进行AI分析的体检记录，任务结束");
                return;
            }

            // 按 userId 分组
            Map<Long, List<HealthCheck>> groupedByUser = unanalyzedList.stream()
                    .collect(Collectors.groupingBy(HealthCheck::getUserId));

            log.info("共找到 {} 条未分析记录，涉及 {} 个用户", unanalyzedList.size(), groupedByUser.size());

            // 多线程遍历每个用户分组，并发执行AI分析
            List<CompletableFuture<Void>> aiFutures = new ArrayList<>();
            for (Map.Entry<Long, List<HealthCheck>> entry : groupedByUser.entrySet()) {
                Long userId = entry.getKey();
                List<HealthCheck> userHealthChecks = entry.getValue();

                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        log.info("处理用户ID: {}，共 {} 条体检记录", userId, userHealthChecks.size());

                        // 将该用户的体检记录转换为 JSON 字符串
                        String jsonString = JSON.toJSONString(userHealthChecks);

                        // 调用 AI 分析服务
                        String trend = aiService.analyzeTrend(jsonString);

                        // 保存 AI 分析结果（存在则更新，不存在则新建）
                        UserBodyTrendAnalysis userBodyTrendAnalysis = userBodyTrendAnalysisRepository
                                .findFirstByUserIdOrderByCreatedAtDesc(userId);
                        if (userBodyTrendAnalysis == null) {
                            userBodyTrendAnalysis = new UserBodyTrendAnalysis();
                            userBodyTrendAnalysis.setUserId(userId);
                        }
                        userBodyTrendAnalysis.setAnalysisResult(trend);
                        userBodyTrendAnalysisRepository.save(userBodyTrendAnalysis);

                        // 将该用户所有体检记录标记为已分析
                        userHealthChecks.forEach(hc -> hc.setAiAnalyzed(true));
                        healthCheckRepository.saveAll(userHealthChecks);

                        log.info("用户ID: {} 分析完成，已标记 {} 条记录", userId, userHealthChecks.size());
                    } catch (Exception e) {
                        log.error("处理用户ID: {} 的体检记录时发生错误", userId, e);
                        // 继续处理下一个用户，不中断整个任务
                    }
                }, aiExecutor);
                aiFutures.add(future);
            }
            // 等待所有用户分析完成
            CompletableFuture.allOf(aiFutures.toArray(new CompletableFuture[0])).join();

            log.info("AI分析定时任务执行完成，共处理 {} 个用户分组", groupedByUser.size());

        } catch (Exception e) {
            log.error("AI分析定时任务执行失败", e);
        } finally {
            isAnalyzing = false;
        }
    }
}

