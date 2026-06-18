package com.example.controller;

import com.example.dto.CellPlanCreateRequest;
import com.example.dto.CellPlanResponse;
import com.example.dto.CellPlanUpdateRequest;
import com.example.dto.CellPlanUpsertResponse;
import com.example.security.SecurityUtils;
import com.example.service.CellPlanService;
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
 * 细胞方案管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/cell-plans")
@RequiredArgsConstructor
@Validated
public class CellPlanController {
    
    private final CellPlanService cellPlanService;
    
    /**
     * 创建或更新细胞方案（根据需求清单ID）
     * 如果需求清单ID存在，则更新；否则创建新记录
     */
    @PostMapping
    public ResponseEntity<?> createCellPlan(@Valid @RequestBody CellPlanCreateRequest request) {
        try {
            CellPlanUpsertResponse upsertResponse = cellPlanService.createCellPlan(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            if (upsertResponse.isUpdate()) {
                response.put("message", "细胞方案更新成功");
            } else {
                response.put("message", "细胞方案创建成功");
            }
            response.put("data", upsertResponse.getCellPlan());
            response.put("isUpdate", upsertResponse.isUpdate());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.warn("创建或更新细胞方案失败: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("创建或更新细胞方案时发生错误", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "创建或更新细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据ID获取细胞方案
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCellPlanById(@PathVariable Long id) {
        try {
            return cellPlanService.getCellPlanById(id)
                    .map(cellPlan -> {
                        Map<String, Object> response = new HashMap<>();
                        response.put("success", true);
                        response.put("data", cellPlan);
                        return ResponseEntity.ok(response);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取细胞方案失败，ID: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据用户ID获取细胞方案列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getCellPlansByUserId(@PathVariable Long userId) {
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
            
            List<CellPlanResponse> cellPlans = cellPlanService.getCellPlansByUserId(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cellPlans);
            response.put("total", cellPlans.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取细胞方案列表失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取细胞方案列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据用户ID分页获取细胞方案
     */
    @GetMapping("/user/{userId}/page")
    public ResponseEntity<?> getCellPlansByUserIdPage(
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
            
            Page<CellPlanResponse> cellPlans = cellPlanService.getCellPlansByUserId(userId, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cellPlans.getContent());
            response.put("total", cellPlans.getTotalElements());
            response.put("page", cellPlans.getNumber());
            response.put("size", cellPlans.getSize());
            response.put("totalPages", cellPlans.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("分页获取细胞方案失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "分页获取细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取指定用户的最新细胞方案
     */
    @GetMapping("/user/{userId}/latest")
    public ResponseEntity<?> getLatestCellPlanByUserId(@PathVariable Long userId) {
        try {
            return cellPlanService.getLatestCellPlanByUserId(userId)
                    .map(cellPlan -> {
                        Map<String, Object> response = new HashMap<>();
                        response.put("success", true);
                        response.put("data", cellPlan);
                        return ResponseEntity.ok(response);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取最新细胞方案失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取最新细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取指定用户的最新10条细胞方案
     */
    @GetMapping("/user/{userId}/latest10")
    public ResponseEntity<?> getLatestCellPlansByUserId(@PathVariable Long userId) {
        try {
            List<CellPlanResponse> cellPlans = cellPlanService.getLatestCellPlansByUserId(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cellPlans);
            response.put("total", cellPlans.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取最新细胞方案列表失败，用户ID: {}", userId, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取最新细胞方案列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 分页获取所有细胞方案
     */
    @GetMapping
    public ResponseEntity<?> getAllCellPlans(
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
            Page<CellPlanResponse> cellPlans;
            if (SecurityUtils.isConsultant()) {
                Long userId = SecurityUtils.getCurrentUserId()
                    .orElseThrow(() -> new IllegalStateException("未登录用户无法访问"));
                cellPlans = cellPlanService.getCellPlansByUserId(userId, pageable);
            } else {
                // 管理员和专家可以查看所有数据
                cellPlans = cellPlanService.getAllCellPlans(pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cellPlans.getContent());
            response.put("total", cellPlans.getTotalElements());
            response.put("page", cellPlans.getNumber());
            response.put("size", cellPlans.getSize());
            response.put("totalPages", cellPlans.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取细胞方案列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取细胞方案列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据时间范围搜索细胞方案
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchCellPlans(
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
            
            Page<CellPlanResponse> cellPlans;
            if (userId != null) {
                cellPlans = cellPlanService.searchCellPlans(userId, startTime, endTime, pageable);
            } else if (startTime != null || endTime != null) {
                cellPlans = cellPlanService.searchCellPlansByDateRange(startTime, endTime, pageable);
            } else {
                cellPlans = cellPlanService.getAllCellPlans(pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cellPlans.getContent());
            response.put("total", cellPlans.getTotalElements());
            response.put("page", cellPlans.getNumber());
            response.put("size", cellPlans.getSize());
            response.put("totalPages", cellPlans.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("搜索细胞方案失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "搜索细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 更新细胞方案
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCellPlan(
            @PathVariable Long id,
            @Valid @RequestBody CellPlanUpdateRequest request) {
        try {
            CellPlanResponse cellPlan = cellPlanService.updateCellPlan(id, request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "细胞方案更新成功");
            response.put("data", cellPlan);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("更新细胞方案失败: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("更新细胞方案时发生错误，ID: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "更新细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 删除细胞方案
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCellPlan(@PathVariable Long id) {
        try {
            cellPlanService.deleteCellPlan(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "细胞方案删除成功");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("删除细胞方案失败: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("删除细胞方案时发生错误，ID: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "删除细胞方案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取细胞方案总数
     */
    @GetMapping("/count")
    public ResponseEntity<?> getTotalCount(@RequestParam(required = false) Long userId) {
        try {
            long count;
            if (userId != null) {
                count = cellPlanService.getCountByUserId(userId);
            } else {
                count = cellPlanService.getTotalCount();
            }
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取细胞方案总数失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取细胞方案总数失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

