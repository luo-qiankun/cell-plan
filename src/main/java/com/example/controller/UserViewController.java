package com.example.controller;

import com.example.dto.UserResponse;
import com.example.entity.DiseaseType;
import com.example.entity.FileInfo;
import com.example.entity.UserRole;
import com.example.security.SecurityUtils;
import com.example.service.MinioService;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户视图控制器
 */
@Slf4j
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserViewController {
    
    private final UserService userService;
    private final MinioService minioService;
    
    /**
     * 显示用户列表页面
     */
    @GetMapping
    public String showUserList(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long minFileCount,
            @RequestParam(required = false) Long maxFileCount,
            @RequestParam(required = false) List<String> diseaseTypes,
            @RequestParam(required = false) String roleFilter,
            Model model) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("ASC") 
                    ? Sort.by(sortBy).ascending() 
                    : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

            // 支持多选疾病类型
            List<DiseaseType> diseaseTypeEnums = null;
            if (diseaseTypes != null && !diseaseTypes.isEmpty()) {
                diseaseTypeEnums = diseaseTypes.stream()
                        .filter(dt -> dt != null && !dt.trim().isEmpty())
                        .map(dt -> {
                            try {
                                return DiseaseType.valueOf(dt.trim());
                            } catch (IllegalArgumentException ex) {
                                log.warn("无效的疾病类型参数: {}", dt);
                                return null;
                            }
                        })
                        .filter(dt -> dt != null)
                        .collect(Collectors.toList());
                if (diseaseTypeEnums.isEmpty()) {
                    diseaseTypeEnums = null;
                }
            }

            // 权限控制：管理员可以查看所有用户，顾问只能查看自己关联的用户，专家只能查看普通用户
            Page<UserResponse> users;
            boolean isAdmin = SecurityUtils.isAdmin();
            boolean isConsultant = SecurityUtils.isConsultant();

            DiseaseType diseaseTypeParam = diseaseTypeEnums != null && !diseaseTypeEnums.isEmpty() ? diseaseTypeEnums.get(0) : null;

            if (isAdmin) {
                // 管理员可以查看所有用户，支持按角色筛选
                UserRole filterRole = null;
                if (roleFilter != null && !roleFilter.trim().isEmpty()) {
                    try {
                        filterRole = UserRole.valueOf(roleFilter.trim().toUpperCase());
                    } catch (IllegalArgumentException e) {
                        log.warn("无效的角色筛选参数: {}", roleFilter);
                    }
                }

                if (filterRole != null) {
                    users = userService.searchUsersWithFiltersAndRole(
                            searchKeyword, minFileCount, maxFileCount, diseaseTypeParam, filterRole, pageable);
                } else {
                    users = userService.searchUsersWithFilters(
                            searchKeyword, minFileCount, maxFileCount, diseaseTypeParam, pageable);
                }
            } else if (isConsultant) {
                // 顾问只能查看自己关联的用户
                Long currentUserId = SecurityUtils.getCurrentUserId()
                        .orElseThrow(() -> new IllegalStateException("无法获取当前登录顾问ID"));
                users = userService.searchUsersWithFiltersByAdvisorId(
                        searchKeyword, minFileCount, maxFileCount, diseaseTypeParam, currentUserId, pageable);
            } else {
                // 专家只能查看普通用户（USER角色）
                users = userService.searchUsersWithFiltersAndRole(
                        searchKeyword, minFileCount, maxFileCount, diseaseTypeParam, UserRole.USER, pageable);
            }

            // 疾病类型筛选下拉数据
            List<DiseaseType> allDiseaseTypes = Arrays.asList(DiseaseType.values());

            model.addAttribute("users", users);
            model.addAttribute("currentPage", page);
            model.addAttribute("size", size);
            model.addAttribute("totalPages", users.getTotalPages());
            model.addAttribute("totalElements", users.getTotalElements());
            model.addAttribute("keyword", keyword);
            model.addAttribute("minFileCount", minFileCount);
            model.addAttribute("maxFileCount", maxFileCount);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("allDiseaseTypes", allDiseaseTypes);
            model.addAttribute("selectedDiseaseTypes", diseaseTypes != null ? diseaseTypes : Collections.emptyList());
            model.addAttribute("selectedRole", roleFilter);
            model.addAttribute("isAdmin", isAdmin);
            model.addAttribute("isConsultant", isConsultant);
            
            return "users";
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            model.addAttribute("error", "获取用户列表失败: " + e.getMessage());
            return "error";
        }
    }

    /**
     * 用户体检报告文件管理页面
     */
    @GetMapping("/{id}/files")
    public String showUserFiles(@PathVariable Long id, Model model) {
        try {
            UserResponse user = userService.getUserById(id)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + id));
            String businessId = user.getCrmId();
            List<FileInfo> files = minioService.getFilesByBusinessId(businessId);

            model.addAttribute("user", user);
            model.addAttribute("businessId", businessId);
            model.addAttribute("files", files);
            model.addAttribute("fileCount", files.size());
            return "user-files";
        } catch (Exception e) {
            log.error("获取用户体检报告文件失败", e);
            model.addAttribute("error", "获取用户体检报告文件失败: " + e.getMessage());
            return "error";
        }
    }
}

