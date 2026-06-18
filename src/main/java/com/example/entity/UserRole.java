package com.example.entity;

/**
 * 用户角色（用于权限控制）
 * 
 * - ADMIN: 管理员，可以查看所有数据
 * - EXPERT: 专家，可以查看所有数据
 * - CONSULTANT: 顾问，只能查看自己的数据
 * - USER: 普通用户，没有登录权限
 */
public enum UserRole {
    /**
     * 普通用户，没有登录权限
     */
    USER,
    
    /**
     * 顾问，只能查看自己的数据
     */
    CONSULTANT,
    
    /**
     * 专家，可以查看所有数据
     */
    EXPERT,
    
    /**
     * 管理员，可以查看所有数据
     */
    ADMIN
}

