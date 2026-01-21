package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface OrderService extends IService<Order> {
    
    /**
     * 根据用户ID获取订单列表
     * 
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> getOrdersByUserId(String userId);
    
    /**
     * 根据订单号获取订单
     * 
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order getOrderByOrderNo(String orderNo);
    
    /**
     * 分页查询订单（管理端）
     * 
     * @param page 当前页
     * @param size 每页大小
     * @param status 订单状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    IPage<Order> getOrdersPage(int page, int size, String status, 
                               LocalDateTime startDate, LocalDateTime endDate, String keyword);
    
    /**
     * 创建订单
     * 
     * @param order 订单信息
     * @return 创建的订单
     */
    Order createOrder(Order order);
    
    /**
     * 更新订单状态
     * 
     * @param orderId 订单ID
     * @param status 新状态
     * @param notes 备注
     * @return 更新结果
     */
    boolean updateOrderStatus(String orderId, String status, String notes);
    
    /**
     * 取消订单
     * 
     * @param orderId 订单ID
     * @param reason 取消原因
     * @return 取消结果
     */
    boolean cancelOrder(String orderId, String reason);
    
    /**
     * 获取订单统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单统计
     */
    OrderStats getOrderStats(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 获取用户订单统计
     * 
     * @param userId 用户ID
     * @return 用户订单统计
     */
    UserOrderStats getUserOrderStats(String userId);
    
    /**
     * 订单统计信息
     */
    public static class OrderStats {
        private Long totalCount;
        private BigDecimal totalAmount;
        private Long paidCount;
        private BigDecimal paidAmount;
        
        public static OrderStatsBuilder builder() {
            return new OrderStatsBuilder();
        }
        
        public static class OrderStatsBuilder {
            private Long totalCount;
            private BigDecimal totalAmount;
            private Long paidCount;
            private BigDecimal paidAmount;
            
            public OrderStatsBuilder totalCount(Long totalCount) {
                this.totalCount = totalCount;
                return this;
            }
            
            public OrderStatsBuilder totalAmount(BigDecimal totalAmount) {
                this.totalAmount = totalAmount;
                return this;
            }
            
            public OrderStatsBuilder paidCount(Long paidCount) {
                this.paidCount = paidCount;
                return this;
            }
            
            public OrderStatsBuilder paidAmount(BigDecimal paidAmount) {
                this.paidAmount = paidAmount;
                return this;
            }
            
            public OrderStats build() {
                OrderStats stats = new OrderStats();
                stats.totalCount = this.totalCount;
                stats.totalAmount = this.totalAmount;
                stats.paidCount = this.paidCount;
                stats.paidAmount = this.paidAmount;
                return stats;
            }
        }
        
        // Getters and setters
        public Long getTotalCount() { return totalCount; }
        public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
        
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        
        public Long getPaidCount() { return paidCount; }
        public void setPaidCount(Long paidCount) { this.paidCount = paidCount; }
        
        public BigDecimal getPaidAmount() { return paidAmount; }
        public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    }
    
    /**
     * 用户订单统计信息
     */
    public static class UserOrderStats {
        private Long totalOrders;
        private Long completedOrders;
        private BigDecimal totalSpent;
        
        public static UserOrderStatsBuilder builder() {
            return new UserOrderStatsBuilder();
        }
        
        public static class UserOrderStatsBuilder {
            private Long totalOrders;
            private Long completedOrders;
            private BigDecimal totalSpent;
            
            public UserOrderStatsBuilder totalOrders(Long totalOrders) {
                this.totalOrders = totalOrders;
                return this;
            }
            
            public UserOrderStatsBuilder completedOrders(Long completedOrders) {
                this.completedOrders = completedOrders;
                return this;
            }
            
            public UserOrderStatsBuilder totalSpent(BigDecimal totalSpent) {
                this.totalSpent = totalSpent;
                return this;
            }
            
            public UserOrderStats build() {
                UserOrderStats stats = new UserOrderStats();
                stats.totalOrders = this.totalOrders;
                stats.completedOrders = this.completedOrders;
                stats.totalSpent = this.totalSpent;
                return stats;
            }
        }
        
        // Getters and setters
        public Long getTotalOrders() { return totalOrders; }
        public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
        
        public Long getCompletedOrders() { return completedOrders; }
        public void setCompletedOrders(Long completedOrders) { this.completedOrders = completedOrders; }
        
        public BigDecimal getTotalSpent() { return totalSpent; }
        public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }
    }
}