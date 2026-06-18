package com.example.security;

import com.example.entity.User;
import com.example.entity.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * 安全工具类，用于获取当前登录用户信息
 */
@Slf4j
public class SecurityUtils {
    
    /**
     * 获取当前登录用户
     */
    public static Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        
        Object principal = authentication.getPrincipal();
        if (principal instanceof AppUserDetails) {
            return Optional.of(((AppUserDetails) principal).getUser());
        }
        
        return Optional.empty();
    }
    
    /**
     * 获取当前登录用户的ID
     */
    public static Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(User::getId);
    }
    
    /**
     * 获取当前登录用户的CRM ID
     */
    public static Optional<String> getCurrentUserCrmId() {
        return getCurrentUser().map(User::getCrmId);
    }
    
    /**
     * 获取当前登录用户的角色
     */
    public static Optional<UserRole> getCurrentUserRole() {
        return getCurrentUser().map(user -> user.getRole() != null ? user.getRole() : UserRole.USER);
    }
    
    /**
     * 检查当前用户是否是管理员或专家（可以查看所有数据）
     */
    public static boolean canViewAllData() {
        Optional<UserRole> role = getCurrentUserRole();
        if (!role.isPresent()) {
            return false;
        }
        UserRole userRole = role.get();
        return userRole == UserRole.ADMIN || userRole == UserRole.EXPERT;
    }
    
    /**
     * 检查当前用户是否是顾问（只能查看自己的数据）
     */
    public static boolean isConsultant() {
        Optional<UserRole> role = getCurrentUserRole();
        return role.isPresent() && role.get() == UserRole.CONSULTANT;
    }
    
    /**
     * 检查当前用户是否是管理员
     */
    public static boolean isAdmin() {
        Optional<UserRole> role = getCurrentUserRole();
        return role.isPresent() && role.get() == UserRole.ADMIN;
    }
}
