package com.example.service;

import com.example.dto.CellPlanCreateRequest;
import com.example.dto.CellPlanResponse;
import com.example.dto.CellPlanUpdateRequest;
import com.example.dto.CellPlanUpsertResponse;
import com.example.entity.CellPlan;
import com.example.entity.User;
import com.example.repository.CellPlanRepository;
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
 * 细胞方案服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CellPlanService {
    
    private final CellPlanRepository cellPlanRepository;
    private final UserRepository userRepository;
    
    /**
     * 创建或更新细胞方案（根据需求清单ID）
     * 如果需求清单ID存在，则更新；否则创建新记录
     */
    @Transactional
    public CellPlanUpsertResponse createCellPlan(CellPlanCreateRequest request) {
        // 根据CRM ID查找用户
        User user = userRepository.findByCrmId(request.getCrmId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，CRM ID: " + request.getCrmId()));
        
        CellPlan cellPlan;
        boolean isUpdate = false;
        
        // 如果提供了需求清单ID，先查询是否存在
        if (request.getRequirementListId() != null && !request.getRequirementListId().trim().isEmpty()) {
            Optional<CellPlan> existingPlan = cellPlanRepository.findByRequirementListId(request.getRequirementListId());
            if (existingPlan.isPresent()) {
                // 存在则更新
                cellPlan = existingPlan.get();
                isUpdate = true;
                // 更新字段
                cellPlan.setUserId(user.getId());
                cellPlan.setPrescriptionTime(request.getPrescriptionTime());
                if (request.getPlanDetails() != null) {
                    cellPlan.setPlanDetails(request.getPlanDetails());
                }
                log.info("更新细胞方案，ID: {}, 需求清单ID: {}, 用户ID: {}", cellPlan.getId(), request.getRequirementListId(), user.getId());
            } else {
                // 不存在则创建
                cellPlan = new CellPlan();
                cellPlan.setUserId(user.getId());
                cellPlan.setRequirementListId(request.getRequirementListId());
                cellPlan.setPrescriptionTime(request.getPrescriptionTime());
                cellPlan.setPlanDetails(request.getPlanDetails());
                log.info("创建细胞方案，需求清单ID: {}, 用户ID: {}", request.getRequirementListId(), user.getId());
            }
        } else {
            // 没有提供需求清单ID，直接创建
            cellPlan = new CellPlan();
            cellPlan.setUserId(user.getId());
            cellPlan.setRequirementListId(request.getRequirementListId());
            cellPlan.setPrescriptionTime(request.getPrescriptionTime());
            cellPlan.setPlanDetails(request.getPlanDetails());
            log.info("创建细胞方案，用户ID: {}", user.getId());
        }
        
        CellPlan savedCellPlan = cellPlanRepository.save(cellPlan);
        if (isUpdate) {
            log.info("更新细胞方案成功，ID: {}, 用户ID: {}, CRM ID: {}", savedCellPlan.getId(), savedCellPlan.getUserId(), request.getCrmId());
        } else {
            log.info("创建细胞方案成功，ID: {}, 用户ID: {}, CRM ID: {}", savedCellPlan.getId(), savedCellPlan.getUserId(), request.getCrmId());
        }
        
        return CellPlanUpsertResponse.builder()
                .isUpdate(isUpdate)
                .cellPlan(convertToResponse(savedCellPlan))
                .build();
    }
    
    /**
     * 根据ID获取细胞方案
     */
    public Optional<CellPlanResponse> getCellPlanById(Long id) {
        return cellPlanRepository.findById(id)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据用户ID获取细胞方案列表
     */
    public List<CellPlanResponse> getCellPlansByUserId(Long userId) {
        return cellPlanRepository.findByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据用户ID获取细胞方案列表，按方案开具时间排序（升序）
     */
    public List<CellPlanResponse> getCellPlansByUserIdOrderByPrescriptionTime(Long userId) {
        return cellPlanRepository.findByUserIdOrderByPrescriptionTimeAsc(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据用户ID获取细胞方案列表，按方案开具时间降序排序（最新的在前）
     */
    public List<CellPlanResponse> getCellPlansByUserIdOrderByPrescriptionTimeDesc(Long userId) {
        return cellPlanRepository.findByUserIdOrderByPrescriptionTimeDesc(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据用户ID分页获取细胞方案
     */
    public Page<CellPlanResponse> getCellPlansByUserId(Long userId, Pageable pageable) {
        return cellPlanRepository.findByUserId(userId, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 分页获取所有细胞方案
     */
    public Page<CellPlanResponse> getAllCellPlans(Pageable pageable) {
        return cellPlanRepository.findAll(pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据时间范围搜索细胞方案
     */
    public Page<CellPlanResponse> searchCellPlansByDateRange(LocalDateTime startTime,
                                                             LocalDateTime endTime,
                                                             Pageable pageable) {
        return cellPlanRepository.findByCreatedAtBetween(startTime, endTime, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据用户ID和时间范围搜索细胞方案
     */
    public Page<CellPlanResponse> searchCellPlans(Long userId,
                                                  LocalDateTime startTime,
                                                  LocalDateTime endTime,
                                                  Pageable pageable) {
        return cellPlanRepository.findByUserIdAndDateRange(userId, startTime, endTime, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 获取指定用户的最新细胞方案
     */
    public Optional<CellPlanResponse> getLatestCellPlanByUserId(Long userId) {
        return Optional.ofNullable(cellPlanRepository.findFirstByUserIdOrderByCreatedAtDesc(userId))
                .map(this::convertToResponse);
    }
    
    /**
     * 获取指定用户的最新10条细胞方案
     */
    public List<CellPlanResponse> getLatestCellPlansByUserId(Long userId) {
        return cellPlanRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 更新细胞方案
     */
    @Transactional
    public CellPlanResponse updateCellPlan(Long id, CellPlanUpdateRequest request) {
        CellPlan cellPlan = cellPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("细胞方案不存在，ID: " + id));
        
        // 更新字段（只更新非空字段）
        if (request.getPrescriptionTime() != null) {
            cellPlan.setPrescriptionTime(request.getPrescriptionTime());
        }
        if (request.getPlanDetails() != null) {
            cellPlan.setPlanDetails(request.getPlanDetails());
        }
        if (request.getRequirementListId() != null && !request.getRequirementListId().trim().isEmpty()) {
            // 验证需求清单ID的唯一性（排除当前记录）
            cellPlanRepository.findByRequirementListId(request.getRequirementListId())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(id)) {
                            throw new IllegalArgumentException("需求清单ID已存在: " + request.getRequirementListId());
                        }
                    });
            cellPlan.setRequirementListId(request.getRequirementListId());
        }
        
        CellPlan updatedCellPlan = cellPlanRepository.save(cellPlan);
        log.info("更新细胞方案成功，ID: {}", updatedCellPlan.getId());
        
        return convertToResponse(updatedCellPlan);
    }
    
    /**
     * 删除细胞方案
     */
    @Transactional
    public void deleteCellPlan(Long id) {
        if (!cellPlanRepository.existsById(id)) {
            throw new IllegalArgumentException("细胞方案不存在，ID: " + id);
        }
        cellPlanRepository.deleteById(id);
        log.info("删除细胞方案成功，ID: {}", id);
    }
    
    /**
     * 获取细胞方案总数
     */
    public long getTotalCount() {
        return cellPlanRepository.count();
    }
    
    /**
     * 直接保存细胞方案实体（用于批量导入等内部场景）
     */
    @Transactional
    public CellPlan saveCellPlan(CellPlan cellPlan) {
        if (cellPlan.getUserId() == null) {
            throw new IllegalArgumentException("保存细胞方案时 userId 不能为空");
        }
        // 可选：校验用户是否存在
        if (!userRepository.existsById(cellPlan.getUserId())) {
            throw new IllegalArgumentException("用户不存在，ID: " + cellPlan.getUserId());
        }
        CellPlan saved = cellPlanRepository.save(cellPlan);
        log.info("保存细胞方案成功，ID: {}, 用户ID: {}", saved.getId(), saved.getUserId());
        return saved;
    }
    
    /**
     * 根据用户ID获取细胞方案总数
     */
    public long getCountByUserId(Long userId) {
        return cellPlanRepository.findByUserId(userId).size();
    }
    
    /**
     * 将CellPlan实体转换为CellPlanResponse DTO
     */
    private CellPlanResponse convertToResponse(CellPlan cellPlan) {
        return CellPlanResponse.builder()
                .id(cellPlan.getId())
                .userId(cellPlan.getUserId())
                .requirementListId(cellPlan.getRequirementListId())
                .prescriptionTime(cellPlan.getPrescriptionTime())
                .planDetails(cellPlan.getPlanDetails())
                .createdAt(cellPlan.getCreatedAt())
                .updatedAt(cellPlan.getUpdatedAt())
                .build();
    }
}

