package com.example.dto;

import com.example.entity.UserRole;
import lombok.Data;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 更新用户请求DTO
 */
@Data
public class UserUpdateRequest {
    
    /**
     * 登录账号（可选）
     */
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    private String username;
    
    /**
     * 密码（可选，如果提供则必须加密）
     */
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password;
    
    /**
     * 邮箱（可选）
     */
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@(.+)$", message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;
    
    /**
     * 手机号（可选）
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String mobile;
    
    /**
     * 用户角色（可选）
     */
    private UserRole role;
}

