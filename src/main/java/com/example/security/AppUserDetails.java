package com.example.security;

import com.example.entity.User;
import com.example.entity.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

/**
 * 将业务 User 适配成 Spring Security 的 UserDetails
 */
public class AppUserDetails implements UserDetails {

    private final User user;
    private final String loginIdentifier;

    public AppUserDetails(User user, String loginIdentifier) {
        this.user = Objects.requireNonNull(user, "user");
        this.loginIdentifier = loginIdentifier;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        UserRole role = user.getRole() == null ? UserRole.USER : user.getRole();
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * 注意：这里返回的是“登录名”（用户输入的 identifier），用于日志或展示；
     * 认证校验实际依赖 getPassword() 与 UserDetailsService 返回的对象。
     */
    @Override
    public String getUsername() {
        if (loginIdentifier != null && !loginIdentifier.trim().isEmpty()) {
            return loginIdentifier.trim();
        }
        // 兜底返回数据库 username
        return user.getUsername() != null ? user.getUsername() : String.valueOf(user.getId());
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // USER 角色没有登录权限
        UserRole role = user.getRole() == null ? UserRole.USER : user.getRole();
        return role != UserRole.USER;
    }
}

