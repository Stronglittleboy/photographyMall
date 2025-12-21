package com.mansha.photography.migration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码迁移助手 - 使用PasswordEncoder Bean来加密密码
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(1000) // 确保在DataInitializer之后执行
public class PasswordMigrationHelper implements CommandLineRunner {
    
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("开始执行密码迁移...");
        
        // 检查是否需要更新admin密码
        String currentPassword = getCurrentAdminPassword();
        if (currentPassword != null && !isValidBCryptHash(currentPassword)) {
            log.info("检测到admin用户密码需要更新");
            updateAdminPassword();
        } else if (currentPassword != null && !passwordEncoder.matches("admin123", currentPassword)) {
            log.info("检测到admin用户密码不匹配，重新加密");
            updateAdminPassword();
        } else {
            log.info("admin用户密码已正确设置");
        }
    }
    
    private String getCurrentAdminPassword() {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT password FROM admins WHERE username = 'admin' AND deleted_at IS NULL", 
                String.class
            );
        } catch (Exception e) {
            log.warn("获取admin密码失败: {}", e.getMessage());
            return null;
        }
    }
    
    private boolean isValidBCryptHash(String password) {
        return password != null && password.startsWith("$2a$") && password.length() == 60;
    }
    
    private void updateAdminPassword() {
        try {
            String encodedPassword = passwordEncoder.encode("admin123");
            log.info("生成新的BCrypt密码哈希: {}", encodedPassword);
            
            int updated = jdbcTemplate.update(
                "UPDATE admins SET password = ?, updated_at = NOW() WHERE username = 'admin' AND deleted_at IS NULL",
                encodedPassword
            );
            
            if (updated > 0) {
                log.info("admin用户密码更新成功");
                
                // 验证密码是否正确
                String newPassword = getCurrentAdminPassword();
                if (passwordEncoder.matches("admin123", newPassword)) {
                    log.info("密码验证成功 - admin123可以正常登录");
                } else {
                    log.error("密码验证失败 - 可能存在问题");
                }
            } else {
                log.error("admin用户密码更新失败");
            }
        } catch (Exception e) {
            log.error("更新admin密码时发生错误: {}", e.getMessage(), e);
        }
    }
}