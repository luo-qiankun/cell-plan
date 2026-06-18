package com.example.dto;

import com.example.entity.UserRole;
import lombok.Data;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 创建用户请求DTO
 */
@Data
public class UserCreateRequest {
    
    /**
     * CRM唯一id（必填）
     */
    @NotBlank(message = "CRM ID不能为空")
    @Size(max = 100, message = "CRM ID长度不能超过100个字符")
    private String crmId;
    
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
     * 用户角色（可选，默认为 USER）
     */
    
    private String role;
    /**
     * 关联顾问的 CRM ID 列表（可选）
     * 批量导入时使用，自动转换为对应顾问的用户 ID
     */
    private List<String> advisorCrmIds;
}

