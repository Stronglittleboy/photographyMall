package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.UserFeedback;
import com.mansha.photography.infrastructure.persistence.mapper.UserFeedbackMapper;
import com.mansha.photography.application.service.UserFeedbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户反馈服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class UserFeedbackServiceImpl extends ServiceImpl<UserFeedbackMapper, UserFeedback> implements UserFeedbackService {

    private static final String CACHE_NAME = "userFeedback";

    /**
     * 根据用户ID获取反馈列表
     */
    @Override
    public List<UserFeedback> getFeedbackByUserId(String userId) {
        log.debug("根据用户ID获取反馈列表: {}", userId);
        
        LambdaQueryWrapper<UserFeedback> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFeedback::getUserId, userId)
                   .orderByDesc(UserFeedback::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 分页查询反馈（管理端）
     */
    @Override
    public IPage<UserFeedback> getFeedbackPage(int page, int size, String type, String status, 
                                               LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("分页查询反馈: page={}, size={}, type={}, status={}", page, size, type, status);
        
        Page<UserFeedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UserFeedback> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(type)) {
            queryWrapper.eq(UserFeedback::getType, type);
        }
        
        if (StrUtil.isNotBlank(status)) {
            queryWrapper.eq(UserFeedback::getStatus, status);
        }
        
        if (startDate != null) {
            queryWrapper.ge(UserFeedback::getCreatedAt, startDate);
        }
        
        if (endDate != null) {
            queryWrapper.le(UserFeedback::getCreatedAt, endDate);
        }
        
        queryWrapper.orderByDesc(UserFeedback::getCreatedAt);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 创建用户反馈
     */
    @Override
    @Transactional
    public boolean createFeedback(UserFeedback userFeedback) {
        log.debug("创建用户反馈: userId={}, type={}", userFeedback.getUserId(), userFeedback.getType());
        
        try {
            // 验证必要字段
            if (userFeedback.getUserId() == null) {
                throw new IllegalArgumentException("用户ID不能为空");
            }
            
            if (StrUtil.isBlank(userFeedback.getContent())) {
                throw new IllegalArgumentException("反馈内容不能为空");
            }
            
            if (userFeedback.getType() == null) {
                throw new IllegalArgumentException("反馈类型不能为空");
            }
            
            // 设置默认状态
            if (userFeedback.getStatus() == null) {
                userFeedback.setStatus(UserFeedback.FeedbackStatus.PENDING);
            }
            
            return this.save(userFeedback);
        } catch (Exception e) {
            log.error("创建用户反馈失败", e);
            return false;
        }
    }

    /**
     * 回复反馈
     */
    @Override
    @Transactional
    public boolean replyFeedback(String feedbackId, String adminReply, String status) {
        log.debug("回复反馈: feedbackId={}, status={}", feedbackId, status);
        
        try {
            UserFeedback feedback = this.getById(feedbackId);
            if (feedback == null) {
                log.warn("反馈不存在: {}", feedbackId);
                return false;
            }
            
            // 验证状态转换
            if (!isValidStatusTransition(feedback.getStatus().name(), status.toUpperCase())) {
                log.warn("无效的状态转换: {} -> {}", feedback.getStatus(), status);
                return false;
            }
            
            feedback.setAdminReply(adminReply);
            feedback.setStatus(UserFeedback.FeedbackStatus.valueOf(status.toUpperCase()));
            
            return this.updateById(feedback);
        } catch (Exception e) {
            log.error("回复反馈失败", e);
            return false;
        }
    }

    /**
     * 更新反馈状态
     */
    @Override
    @Transactional
    public boolean updateFeedbackStatus(String feedbackId, String status) {
        log.debug("更新反馈状态: feedbackId={}, status={}", feedbackId, status);
        
        try {
            UserFeedback feedback = this.getById(feedbackId);
            if (feedback == null) {
                log.warn("反馈不存在: {}", feedbackId);
                return false;
            }
            
            // 验证状态转换
            if (!isValidStatusTransition(feedback.getStatus().name(), status.toUpperCase())) {
                log.warn("无效的状态转换: {} -> {}", feedback.getStatus(), status);
                return false;
            }
            
            feedback.setStatus(UserFeedback.FeedbackStatus.valueOf(status.toUpperCase()));
            return this.updateById(feedback);
        } catch (Exception e) {
            log.error("更新反馈状态失败", e);
            return false;
        }
    }

    /**
     * 获取反馈统计
     */
    @Override
    public FeedbackStats getFeedbackStats(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("获取反馈统计: startDate={}, endDate={}", startDate, endDate);
        
        try {
            LambdaQueryWrapper<UserFeedback> baseQuery = new LambdaQueryWrapper<>();
            
            if (startDate != null) {
                baseQuery.ge(UserFeedback::getCreatedAt, startDate);
            }
            
            if (endDate != null) {
                baseQuery.le(UserFeedback::getCreatedAt, endDate);
            }
            
            // 总数
            long totalCount = this.count(baseQuery);
            
            // 各状态统计
            LambdaQueryWrapper<UserFeedback> pendingQuery = baseQuery.clone();
            pendingQuery.eq(UserFeedback::getStatus, "pending");
            long pendingCount = this.count(pendingQuery);
            
            LambdaQueryWrapper<UserFeedback> processingQuery = baseQuery.clone();
            processingQuery.eq(UserFeedback::getStatus, "processing");
            long processingCount = this.count(processingQuery);
            
            LambdaQueryWrapper<UserFeedback> resolvedQuery = baseQuery.clone();
            resolvedQuery.eq(UserFeedback::getStatus, "resolved");
            long resolvedCount = this.count(resolvedQuery);
            
            LambdaQueryWrapper<UserFeedback> closedQuery = baseQuery.clone();
            closedQuery.eq(UserFeedback::getStatus, "closed");
            long closedCount = this.count(closedQuery);
            
            return FeedbackStats.builder()
                    .totalCount(totalCount)
                    .pendingCount(pendingCount)
                    .processingCount(processingCount)
                    .resolvedCount(resolvedCount)
                    .closedCount(closedCount)
                    .build();
        } catch (Exception e) {
            log.error("获取反馈统计失败", e);
            return FeedbackStats.builder()
                    .totalCount(0L)
                    .pendingCount(0L)
                    .processingCount(0L)
                    .resolvedCount(0L)
                    .closedCount(0L)
                    .build();
        }
    }

    /**
     * 获取待处理反馈数量
     */
    @Override
    @Cacheable(value = CACHE_NAME, key = "'pending_count'")
    public long getPendingFeedbackCount() {
        log.debug("获取待处理反馈数量");
        
        LambdaQueryWrapper<UserFeedback> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFeedback::getStatus, "pending");
        
        return this.count(queryWrapper);
    }

    /**
     * 验证状态转换是否有效
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // 定义有效的状态转换
        switch (currentStatus) {
            case "pending":
                return "processing".equals(newStatus) || "closed".equals(newStatus);
            case "processing":
                return "resolved".equals(newStatus) || "closed".equals(newStatus);
            case "resolved":
                return "closed".equals(newStatus);
            case "closed":
                return false; // 已关闭的反馈不能再改变状态
            default:
                return false;
        }
    }
}