package com.example.controller;

import com.example.dto.HealthCheckCreateRequest;
import com.example.dto.HealthCheckResponse;
import com.example.dto.HealthCheckUpdateRequest;
import com.example.security.SecurityUtils;
import com.example.service.HealthCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 健康体检结果管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/health-checks")
@RequiredArgsConstructor
@Validated
public class HealthCheckController {
    
    private final HealthCheckService healthCheckService;
    
    /**
     * 创建健康体检记录
     */
    @PostMapping
    public ResponseEntity<?> createHealthCheck(@Valid @RequestBody HealthCheckCreateRequest request) {
        try {
            HealthCheckResponse healthCheck = healthCheckService.createHealthCheck(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "健康体检记录创建成功");
            response.put("data", healthCheck);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.warn("创建健康体检记录失败: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("创建健康体检记录时发生错误", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "创建健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据ID获取健康体检记录
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getHealthCheckById(@PathVariable Long id) {
        try {
            return healthCheckService.getHealthCheckById(id)
                    .map(healthCheck -> {
                        Map<String, Object> response = new HashMap<>();
                        response.put("success", true);
                        response.put("data", healthCheck);
                        return ResponseEntity.ok(response);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取健康体检记录失败，ID: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据用户ID获取健康体检记录列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getHealthChecksByUserId(@PathVariable Long userId) {
        try {
            // 权限控制：顾问只能查看自己的数据
            if (SecurityUtils.isConsultant()) {
                Long currentUserId = SecurityUtils.getCurrentUserId()
                    .orElseThrow(() -> new IllegalStateException("未登录用户无法访问"));
                if (!currentUserId.equals(userId)) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "无权访问其他用户的数据");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
                }
            }
            
            List<HealthCheckResponse> healthChecks = healthCheckService.getHealthChecksByUserId(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", healthChecks);
            response.put("total", healthChecks.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取健康体检记录列表失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取健康体检记录列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据用户ID分页获取健康体检记录
     */
    @GetMapping("/user/{userId}/page")
    public ResponseEntity<?> getHealthChecksByUserIdPage(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("ASC")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<HealthCheckResponse> healthChecks = healthCheckService.getHealthChecksByUserId(userId, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", healthChecks.getContent());
            response.put("total", healthChecks.getTotalElements());
            response.put("page", healthChecks.getNumber());
            response.put("size", healthChecks.getSize());
            response.put("totalPages", healthChecks.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("分页获取健康体检记录失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "分页获取健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取指定用户的最新体检记录
     */
    @GetMapping("/user/{userId}/latest")
    public ResponseEntity<?> getLatestHealthCheckByUserId(@PathVariable Long userId) {
        try {
            return healthCheckService.getLatestHealthCheckByUserId(userId)
                    .map(healthCheck -> {
                        Map<String, Object> response = new HashMap<>();
                        response.put("success", true);
                        response.put("data", healthCheck);
                        return ResponseEntity.ok(response);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取最新健康体检记录失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取最新健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取指定用户的最新10条体检记录
     */
    @GetMapping("/user/{userId}/latest10")
    public ResponseEntity<?> getLatestHealthChecksByUserId(@PathVariable Long userId) {
        try {
            List<HealthCheckResponse> healthChecks = healthCheckService.getLatestHealthChecksByUserId(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", healthChecks);
            response.put("total", healthChecks.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取最新健康体检记录列表失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取最新健康体检记录列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 分页获取所有健康体检记录
     */
    @GetMapping
    public ResponseEntity<?> getAllHealthChecks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("ASC")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // 权限控制：顾问只能查看自己的数据
            Page<HealthCheckResponse> healthChecks;
            if (SecurityUtils.isConsultant()) {
                Long userId = SecurityUtils.getCurrentUserId()
                    .orElseThrow(() -> new IllegalStateException("未登录用户无法访问"));
                healthChecks = healthCheckService.getHealthChecksByUserId(userId, pageable);
            } else {
                // 管理员和专家可以查看所有数据
                healthChecks = healthCheckService.getAllHealthChecks(pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", healthChecks.getContent());
            response.put("total", healthChecks.getTotalElements());
            response.put("page", healthChecks.getNumber());
            response.put("size", healthChecks.getSize());
            response.put("totalPages", healthChecks.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取健康体检记录列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取健康体检记录列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据时间范围搜索健康体检记录
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchHealthChecks(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("ASC")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<HealthCheckResponse> healthChecks;
            if (userId != null) {
                healthChecks = healthCheckService.searchHealthChecks(userId, startTime, endTime, pageable);
            } else if (startTime != null || endTime != null) {
                healthChecks = healthCheckService.searchHealthChecksByDateRange(startTime, endTime, pageable);
            } else {
                healthChecks = healthCheckService.getAllHealthChecks(pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", healthChecks.getContent());
            response.put("total", healthChecks.getTotalElements());
            response.put("page", healthChecks.getNumber());
            response.put("size", healthChecks.getSize());
            response.put("totalPages", healthChecks.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("搜索健康体检记录失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "搜索健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 更新健康体检记录
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateHealthCheck(
            @PathVariable Long id,
            @Valid @RequestBody HealthCheckUpdateRequest request) {
        try {
            HealthCheckResponse healthCheck = healthCheckService.updateHealthCheck(id, request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "健康体检记录更新成功");
            response.put("data", healthCheck);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("更新健康体检记录失败: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("更新健康体检记录时发生错误，ID: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "更新健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 删除健康体检记录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHealthCheck(@PathVariable Long id) {
        try {
            healthCheckService.deleteHealthCheck(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "健康体检记录删除成功");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("删除健康体检记录失败: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("删除健康体检记录时发生错误，ID: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "删除健康体检记录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取健康体检记录总数
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalCount(@RequestParam(required = false) Long userId) {
        try {
            long count;
            if (userId != null) {
                count = healthCheckService.getCountByUserId(userId);
            } else {
                count = healthCheckService.getTotalCount();
            }
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取健康体检记录总数失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取健康体检记录总数失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

