package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 本项目页面/接口大量使用 fetch(FormData) POST；未适配 CSRF token 前先禁用，避免功能被拦截
                .csrf().disable()
                .authorizeRequests()
                // 登录页与错误页放行
                .antMatchers("/login", "/error").permitAll()
                // 常见静态资源放行（即使当前没有 static 目录也不影响）
                .antMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                // 用户列表页面：管理员、专家、顾问均可访问（仅展示/查看，无管理权限）
                .antMatchers("/users/**").hasAnyRole("ADMIN", "EXPERT", "CONSULTANT")
                // 批量创建用户、批量上传文件接口对外放行
                .antMatchers("/api/users/batch", "/api/files/upload/batch").permitAll()
                // 细胞方案创建/更新接口放行
                .antMatchers(HttpMethod.POST, "/api/cell-plans").permitAll()
                .antMatchers("/api/users/**").hasRole("ADMIN")
                // 其余API需要登录（USER 角色无法登录，已在 AppUserDetails.isEnabled() 中处理）
                .antMatchers("/api/**").authenticated()
                // 其余页面/接口一律需要登录
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
                .and()
                .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll();

        return http.build();
    }
}

