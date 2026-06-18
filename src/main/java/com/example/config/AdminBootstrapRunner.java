package com.example.config;

import com.example.entity.User;
import com.example.entity.UserRole;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化一个默认管理员账号，避免“加了登录但没人能登录”。
 *
 * 仅用于开发/内网环境：生产环境建议关闭并通过后台或迁移脚本创建账号。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Value("${app.security.bootstrap-admin.enabled:true}")
    private boolean enabled;

    @Value("${app.security.bootstrap-admin.username:admin}")
    private String username;

    @Value("${app.security.bootstrap-admin.password:}")
    private String password;

    @Value("${app.security.bootstrap-admin.crm-id:admin}")
    private String crmId;

    @Override
    public void run(String... args) {
        // 第一步：迁移数据库，为所有现有用户设置默认 role
        migrateUserRoles();
        
        // 第二步：初始化默认管理员账号
        if (!enabled) {
            log.info("默认管理员初始化已关闭（app.security.bootstrap-admin.enabled=false）");
            return;
        }

        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password.trim();
        String c = crmId == null ? "" : crmId.trim();

        if (u.isEmpty() || p.isEmpty() || c.isEmpty()) {
            log.warn("默认管理员配置不完整，跳过初始化（username/password/crm-id 不能为空）");
            return;
        }

        boolean exists = userRepository.existsByUsername(u);
        if (exists) {
            log.info("默认管理员账号已存在，跳过初始化：{}", u);
            return;
        }

        User admin = new User();
        admin.setCrmId(c);
        admin.setUsername(u);
        admin.setPasswordHash(passwordEncoder.encode(p));
        admin.setRole(UserRole.ADMIN);

        userRepository.save(admin);
        log.warn("已初始化默认管理员账号：{}（请尽快修改默认密码或关闭 bootstrap）", u);
    }
    
    /**
     * 数据迁移：为所有 role 为 null 或空字符串的用户设置默认值 USER
     */
    private void migrateUserRoles() {
        try {
            // 检查 role 字段是否存在
            boolean columnExists = checkColumnExists("user", "role");
            
            if (!columnExists) {
                // 如果字段不存在，先添加字段
                log.info("检测到 user 表缺少 role 字段，正在添加...");
                jdbcTemplate.execute("ALTER TABLE `user` ADD COLUMN `role` VARCHAR(20) DEFAULT NULL COMMENT '用户角色'");
                log.info("已添加 role 字段到 user 表");
            }
            
            // 更新所有 role 为 null 或空字符串的记录
            int updated = jdbcTemplate.update(
                "UPDATE `user` SET `role` = ? WHERE `role` IS NULL OR `role` = ''",
                UserRole.USER.name()
            );
            
            if (updated > 0) {
                log.info("已为 {} 个用户设置默认角色 USER", updated);
            }
        } catch (Exception e) {
            log.warn("迁移用户角色时出错（可能是字段已存在或其他原因），继续执行: {}", e.getMessage());
            // 不抛出异常，避免影响应用启动
        }
    }
    
    /**
     * 检查表中是否存在指定字段
     */
    private boolean checkColumnExists(String tableName, String columnName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class,
                tableName, columnName
            );
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查字段是否存在时出错: {}", e.getMessage());
            return false;
        }
    }
}

