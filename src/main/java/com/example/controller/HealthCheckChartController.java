package com.example.controller;

import com.example.dto.CellPlanResponse;
import com.example.dto.HealthCheckResponse;
import com.example.dto.UserResponse;
import com.example.entity.UserBodyTrendAnalysis;
import com.example.repository.UserBodyTrendAnalysisRepository;
import com.example.service.CellPlanService;
import com.example.service.HealthCheckService;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 健康体检结果图表展示控制器
 */
@Slf4j
@Controller
@RequestMapping("/health-check-charts")
@RequiredArgsConstructor
public class HealthCheckChartController {
    
    private final HealthCheckService healthCheckService;
    private final CellPlanService cellPlanService;
    private final UserService userService;
    private final UserBodyTrendAnalysisRepository userBodyTrendAnalysisRepository;
    
    /**
     * 显示用户的体检报告图表页面
     */
    @GetMapping("/user/{userId}")
    public String showChartPage(@PathVariable Long userId, Model model) {
        try {
            // 获取用户信息
            UserResponse user = userService.getUserById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + userId));
            
            // 获取用户的体检报告列表，按报告时间排序
            List<HealthCheckResponse> healthChecks = healthCheckService.getHealthChecksByUserIdOrderByReportTime(userId);
            // 获取用户的细胞方案列表，按方案开具时间降序排序（最新的在前）
            List<CellPlanResponse> cellPlans = cellPlanService.getCellPlansByUserIdOrderByPrescriptionTimeDesc(userId);
            
            model.addAttribute("user", user);
            model.addAttribute("userId", userId);
            model.addAttribute("healthChecks", healthChecks);
            model.addAttribute("totalCount", healthChecks.size());
            model.addAttribute("cellPlans", cellPlans);
            // 获取用户最新一条身体趋势AI分析结果
            UserBodyTrendAnalysis bodyTrendAnalysis = userBodyTrendAnalysisRepository.findFirstByUserIdOrderByCreatedAtDesc(userId);
            model.addAttribute("bodyTrendAnalysis", bodyTrendAnalysis);
            return "health-check-chart";
        } catch (Exception e) {
            log.error("获取用户体检报告列表失败，用户ID: {}", userId, e);
            model.addAttribute("error", "获取体检报告列表失败: " + e.getMessage());
            return "error";
        }
    }
}

