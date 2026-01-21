package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.User;

/**
 * 用户服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface UserService extends IService<User> {
    
    /**
     * 根据小红书OpenID获取用户
     * 
     * @param openId 小红书OpenID
     * @return 用户信息
     */
    User getUserByOpenId(String openId);
    
    /**
     * 创建或更新用户信息
     * 
     * @param user 用户信息
     * @return 用户信息
     */
    User createOrUpdateUser(User user);
    
    /**
     * 更新用户手机号
     * 
     * @param userId 用户ID
     * @param phone 手机号
     * @return 更新结果
     */
    boolean updateUserPhone(String userId, String phone);
    
    /**
     * 获取用户统计信息
     * 
     * @param userId 用户ID
     * @return 用户统计信息
     */
    UserStats getUserStats(String userId);
    
    /**
     * 检查用户是否存在
     * 
     * @param openId 小红书OpenID
     * @return 是否存在
     */
    boolean existsByOpenId(String openId);
    
    /**
     * 获取活跃用户数量
     * 
     * @return 活跃用户数量
     */
    long getActiveUserCount();
    
    /**
     * 用户统计信息
     */
    public static class UserStats {
        private Long orderCount;
        private Long appointmentCount;
        private Double totalSpent;
        
        public static UserStatsBuilder builder() {
            return new UserStatsBuilder();
        }
        
        public static class UserStatsBuilder {
            private Long orderCount;
            private Long appointmentCount;
            private Double totalSpent;
            
            public UserStatsBuilder orderCount(Long orderCount) {
                this.orderCount = orderCount;
                return this;
            }
            
            public UserStatsBuilder appointmentCount(Long appointmentCount) {
                this.appointmentCount = appointmentCount;
                return this;
            }
            
            public UserStatsBuilder totalSpent(Double totalSpent) {
                this.totalSpent = totalSpent;
                return this;
            }
            
            public UserStats build() {
                UserStats stats = new UserStats();
                stats.orderCount = this.orderCount;
                stats.appointmentCount = this.appointmentCount;
                stats.totalSpent = this.totalSpent;
                return stats;
            }
        }
        
        // Getters and setters
        public Long getOrderCount() { return orderCount; }
        public void setOrderCount(Long orderCount) { this.orderCount = orderCount; }
        
        public Long getAppointmentCount() { return appointmentCount; }
        public void setAppointmentCount(Long appointmentCount) { this.appointmentCount = appointmentCount; }
        
        public Double getTotalSpent() { return totalSpent; }
        public void setTotalSpent(Double totalSpent) { this.totalSpent = totalSpent; }
    }
}