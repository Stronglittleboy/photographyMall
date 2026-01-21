package com.mansha.photography.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mansha.photography.infrastructure.persistence.entity.UserFeedback;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户反馈服务接口
 * 
 * @author Kiro
 * @since 2024-12-20
 */
public interface UserFeedbackService extends IService<UserFeedback> {
    
    /**
     * 根据用户ID获取反馈列表
     * 
     * @param userId 用户ID
     * @return 反馈列表
     */
    List<UserFeedback> getFeedbackByUserId(String userId);
    
    /**
     * 分页查询反馈（管理端）
     * 
     * @param page 当前页
     * @param size 每页大小
     * @param type 反馈类型
     * @param status 处理状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页结果
     */
    IPage<UserFeedback> getFeedbackPage(int page, int size, String type, String status, 
                                        LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 创建用户反馈
     * 
     * @param userFeedback 反馈信息
     * @return 创建结果
     */
    boolean createFeedback(UserFeedback userFeedback);
    
    /**
     * 回复反馈
     * 
     * @param feedbackId 反馈ID
     * @param adminReply 管理员回复
     * @param status 处理状态
     * @return 回复结果
     */
    boolean replyFeedback(String feedbackId, String adminReply, String status);
    
    /**
     * 更新反馈状态
     * 
     * @param feedbackId 反馈ID
     * @param status 新状态
     * @return 更新结果
     */
    boolean updateFeedbackStatus(String feedbackId, String status);
    
    /**
     * 获取反馈统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 反馈统计
     */
    FeedbackStats getFeedbackStats(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 获取待处理反馈数量
     * 
     * @return 待处理数量
     */
    long getPendingFeedbackCount();
    
    /**
     * 反馈统计信息
     */
    public static class FeedbackStats {
        private Long totalCount;
        private Long pendingCount;
        private Long processingCount;
        private Long resolvedCount;
        private Long closedCount;
        
        public static FeedbackStatsBuilder builder() {
            return new FeedbackStatsBuilder();
        }
        
        public static class FeedbackStatsBuilder {
            private Long totalCount;
            private Long pendingCount;
            private Long processingCount;
            private Long resolvedCount;
            private Long closedCount;
            
            public FeedbackStatsBuilder totalCount(Long totalCount) {
                this.totalCount = totalCount;
                return this;
            }
            
            public FeedbackStatsBuilder pendingCount(Long pendingCount) {
                this.pendingCount = pendingCount;
                return this;
            }
            
            public FeedbackStatsBuilder processingCount(Long processingCount) {
                this.processingCount = processingCount;
                return this;
            }
            
            public FeedbackStatsBuilder resolvedCount(Long resolvedCount) {
                this.resolvedCount = resolvedCount;
                return this;
            }
            
            public FeedbackStatsBuilder closedCount(Long closedCount) {
                this.closedCount = closedCount;
                return this;
            }
            
            public FeedbackStats build() {
                FeedbackStats stats = new FeedbackStats();
                stats.totalCount = this.totalCount;
                stats.pendingCount = this.pendingCount;
                stats.processingCount = this.processingCount;
                stats.resolvedCount = this.resolvedCount;
                stats.closedCount = this.closedCount;
                return stats;
            }
        }
        
        // Getters and setters
        public Long getTotalCount() { return totalCount; }
        public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
        
        public Long getPendingCount() { return pendingCount; }
        public void setPendingCount(Long pendingCount) { this.pendingCount = pendingCount; }
        
        public Long getProcessingCount() { return processingCount; }
        public void setProcessingCount(Long processingCount) { this.processingCount = processingCount; }
        
        public Long getResolvedCount() { return resolvedCount; }
        public void setResolvedCount(Long resolvedCount) { this.resolvedCount = resolvedCount; }
        
        public Long getClosedCount() { return closedCount; }
        public void setClosedCount(Long closedCount) { this.closedCount = closedCount; }
    }
}