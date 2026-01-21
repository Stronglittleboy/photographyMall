package com.mansha.photography.domain.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mansha.photography.infrastructure.persistence.entity.Order;
import com.mansha.photography.infrastructure.persistence.mapper.OrderMapper;
import com.mansha.photography.application.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.date.DateUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务实现类
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderMapper orderMapper;
    
    public OrderServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    /**
     * 根据用户ID获取订单列表
     */
    @Override
    public List<Order> getOrdersByUserId(String userId) {
        log.debug("根据用户ID获取订单列表: {}", userId);
        
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getUserId, userId)
                   .orderByDesc(Order::getCreatedAt);
        
        return this.list(queryWrapper);
    }

    /**
     * 根据订单号获取订单
     */
    @Override
    public Order getOrderByOrderNo(String orderNo) {
        log.debug("根据订单号获取订单: {}", orderNo);
        
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getOrderNo, orderNo);
        
        return this.getOne(queryWrapper);
    }

    /**
     * 分页查询订单（管理端）
     */
    @Override
    public IPage<Order> getOrdersPage(int page, int size, String status, 
                                      LocalDateTime startDate, LocalDateTime endDate, String keyword) {
        log.debug("分页查询订单: page={}, size={}, status={}, keyword={}", 
                 page, size, status, keyword);
        
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(status)) {
            queryWrapper.eq(Order::getStatus, status);
        }
        
        if (startDate != null) {
            queryWrapper.ge(Order::getCreatedAt, startDate);
        }
        
        if (endDate != null) {
            queryWrapper.le(Order::getCreatedAt, endDate);
        }
        
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> wrapper
                .like(Order::getOrderNo, keyword)
            );
        }
        
        queryWrapper.orderByDesc(Order::getCreatedAt);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 创建订单
     */
    @Override
    @Transactional
    public Order createOrder(Order order) {
        log.debug("创建订单: {}", order.getOrderNo());
        
        try {
            // 生成订单号（如果未提供）
            if (StrUtil.isBlank(order.getOrderNo())) {
                order.setOrderNo(generateOrderNo());
            }
            
            // 验证订单金额
            if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("订单金额必须大于0");
            }
            
            // 设置默认状态
            if (order.getStatus() == null) {
                order.setStatus(Order.OrderStatus.PENDING);
            }
            
            this.save(order);
            return order;
        } catch (Exception e) {
            log.error("创建订单失败", e);
            throw new RuntimeException("订单创建失败", e);
        }
    }

    /**
     * 更新订单状态
     */
    @Override
    @Transactional
    public boolean updateOrderStatus(String orderId, String status, String notes) {
        log.debug("更新订单状态: orderId={}, status={}, notes={}", orderId, status, notes);
        
        try {
            Order order = this.getById(orderId);
            if (order == null) {
                log.warn("订单不存在: {}", orderId);
                return false;
            }
            
            // 验证状态转换
            if (!isValidStatusTransition(order.getStatus().name(), status.toUpperCase())) {
                log.warn("无效的状态转换: {} -> {}", order.getStatus(), status);
                return false;
            }
            
            order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
            if (StrUtil.isNotBlank(notes)) {
                order.setNotes(notes);
            }
            
            // 如果是支付状态，记录支付时间
            if ("paid".equals(status)) {
                order.setPaymentTime(LocalDateTime.now());
            }
            
            return this.updateById(order);
        } catch (Exception e) {
            log.error("更新订单状态失败", e);
            return false;
        }
    }

    /**
     * 取消订单
     */
    @Override
    @Transactional
    public boolean cancelOrder(String orderId, String reason) {
        log.debug("取消订单: orderId={}, reason={}", orderId, reason);
        
        try {
            Order order = this.getById(orderId);
            if (order == null) {
                log.warn("订单不存在: {}", orderId);
                return false;
            }
            
            // 只有待支付和已支付的订单可以取消
            if (!"pending".equals(order.getStatus()) && !"paid".equals(order.getStatus())) {
                log.warn("订单状态不允许取消: {}", order.getStatus());
                return false;
            }
            
            order.setStatus(Order.OrderStatus.CANCELLED);
            order.setNotes(reason);
            
            return this.updateById(order);
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return false;
        }
    }

    /**
     * 获取订单统计
     */
    @Override
    public OrderStats getOrderStats(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("获取订单统计: startDate={}, endDate={}", startDate, endDate);
        
        try {
            return orderMapper.getOrderStats(startDate, endDate);
        } catch (Exception e) {
            log.error("获取订单统计失败", e);
            return OrderStats.builder()
                    .totalCount(0L)
                    .totalAmount(BigDecimal.ZERO)
                    .paidCount(0L)
                    .paidAmount(BigDecimal.ZERO)
                    .build();
        }
    }

    /**
     * 获取用户订单统计
     */
    @Override
    public UserOrderStats getUserOrderStats(String userId) {
        log.debug("获取用户订单统计: {}", userId);
        
        try {
            return orderMapper.getUserOrderStats(userId);
        } catch (Exception e) {
            log.error("获取用户订单统计失败", e);
            return UserOrderStats.builder()
                    .totalOrders(0L)
                    .completedOrders(0L)
                    .totalSpent(BigDecimal.ZERO)
                    .build();
        }
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        // 格式: ORD + 年月日 + 6位随机数
        String dateStr = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String randomStr = String.format("%06d", (int)(Math.random() * 1000000));
        return "ORD" + dateStr + randomStr;
    }

    /**
     * 验证状态转换是否有效
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // 定义有效的状态转换
        switch (currentStatus) {
            case "pending":
                return "paid".equals(newStatus) || "cancelled".equals(newStatus);
            case "paid":
                return "confirmed".equals(newStatus) || "cancelled".equals(newStatus);
            case "confirmed":
                return "completed".equals(newStatus);
            case "completed":
            case "cancelled":
                return false; // 已完成或已取消的订单不能再改变状态
            default:
                return false;
        }
    }
}