package com.mansha.photography.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mansha.photography.application.dto.*;
import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.infrastructure.persistence.entity.Order;
import com.mansha.photography.application.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单管理控制器 - L1入口层用户交互入口
 * 
 * 提供订单创建、查询、状态管理等功能的RESTful API接口
 * 支持用户端订单操作和管理端订单管理功能
 * 
 * @author Kiro
 * @since 2025-01-03
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     * 
     * 用户端API，用于创建新的订单
     * 
     * @param request 创建订单请求
     * @return 创建的订单信息
     */
    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        log.info("创建订单请求: userId={}, shopId={}, totalAmount={}", 
                request.getUserId(), request.getShopId(), request.getTotalAmount());

        try {
            // 构建订单实体
            Order order = new Order();
            order.setUserId(request.getUserId());
            order.setShopId(request.getShopId());
            order.setTotalAmount(request.getTotalAmount());
            order.setPaymentMethod(request.getPaymentMethod());
            order.setNotes(request.getNotes());

            // 转换服务项目列表
            if (request.getServiceItems() != null) {
                List<Order.OrderItem> orderItems = request.getServiceItems().stream()
                        .map(item -> {
                            Order.OrderItem orderItem = new Order.OrderItem();
                            orderItem.setServiceId(item.getServiceId());
                            orderItem.setServiceName(item.getServiceName());
                            orderItem.setPrice(item.getPrice());
                            orderItem.setQuantity(item.getQuantity());
                            orderItem.setSubtotal(item.getSubtotal());
                            return orderItem;
                        })
                        .collect(Collectors.toList());
                order.setServiceItems(orderItems);
            }

            // 创建订单
            Order createdOrder = orderService.createOrder(order);
            OrderResponse response = OrderResponse.fromEntity(createdOrder);

            log.info("订单创建成功: orderNo={}, orderId={}", 
                    createdOrder.getOrderNo(), createdOrder.getId());

            return ResponseEntity.ok(ApiResponse.success(response, "订单创建成功"));

        } catch (IllegalArgumentException e) {
            log.warn("订单创建参数错误: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "参数错误: " + e.getMessage()));
        } catch (Exception e) {
            log.error("订单创建失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "订单创建失败"));
        }
    }

    /**
     * 根据用户ID获取订单列表
     * 
     * 用户端API，获取指定用户的所有订单
     * 
     * @param userId 用户ID
     * @return 用户订单列表
     */
    @GetMapping("/user/{userId}/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getUserOrders(
            @PathVariable @NotBlank(message = "用户ID不能为空") String userId) {
        log.info("获取用户订单列表: userId={}", userId);

        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            List<OrderResponse> responses = orders.stream()
                    .map(OrderResponse::fromEntity)
                    .collect(Collectors.toList());

            log.info("获取用户订单列表成功: userId={}, count={}", userId, responses.size());
            return ResponseEntity.ok(ApiResponse.success(responses, "获取订单列表成功"));

        } catch (Exception e) {
            log.error("获取用户订单列表失败: userId={}", userId, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "获取订单列表失败"));
        }
    }

    /**
     * 根据订单号获取订单详情
     * 
     * 通用API，根据订单号获取订单详细信息
     * 
     * @param orderNo 订单号
     * @return 订单详情
     */
    @GetMapping("/orders/{orderNo}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByOrderNo(
            @PathVariable @NotBlank(message = "订单号不能为空") String orderNo) {
        log.info("获取订单详情: orderNo={}", orderNo);

        try {
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order == null) {
                log.warn("订单不存在: orderNo={}", orderNo);
                return ResponseEntity.notFound().build();
            }

            OrderResponse response = OrderResponse.fromEntity(order);
            log.info("获取订单详情成功: orderNo={}, orderId={}", orderNo, order.getId());
            return ResponseEntity.ok(ApiResponse.success(response, "获取订单详情成功"));

        } catch (Exception e) {
            log.error("获取订单详情失败: orderNo={}", orderNo, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "获取订单详情失败"));
        }
    }

    /**
     * 分页查询订单列表（管理端）
     * 
     * 管理端API，支持条件筛选和分页查询订单
     * 
     * @param page 当前页码，默认1
     * @param size 每页大小，默认10
     * @param status 订单状态筛选
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param keyword 搜索关键词
     * @return 分页订单列表
     */
    @GetMapping("/admin/orders")
    public ResponseEntity<ApiResponse<IPage<OrderResponse>>> getOrdersPage(
            @RequestParam(defaultValue = "1") @Positive(message = "页码必须大于0") int page,
            @RequestParam(defaultValue = "10") @Positive(message = "每页大小必须大于0") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String keyword) {
        log.info("分页查询订单列表: page={}, size={}, status={}, keyword={}", 
                page, size, status, keyword);

        try {
            IPage<Order> orderPage = orderService.getOrdersPage(page, size, status, startDate, endDate, keyword);
            
            // 转换为响应DTO
            IPage<OrderResponse> responsePage = orderPage.convert(OrderResponse::fromEntity);

            log.info("分页查询订单列表成功: total={}, pages={}", 
                    responsePage.getTotal(), responsePage.getPages());
            return ResponseEntity.ok(ApiResponse.success(responsePage, "获取订单列表成功"));

        } catch (Exception e) {
            log.error("分页查询订单列表失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "获取订单列表失败"));
        }
    }

    /**
     * 更新订单状态（管理端）
     * 
     * 管理端API，用于更新订单状态
     * 
     * @param orderId 订单ID
     * @param request 状态更新请求
     * @return 更新结果
     */
    @PutMapping("/admin/orders/{orderId}/status")
    public ResponseEntity<ApiResponse<Void>> updateOrderStatus(
            @PathVariable @NotBlank(message = "订单ID不能为空") String orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        log.info("更新订单状态: orderId={}, status={}", orderId, request.getStatus());

        try {
            boolean success = orderService.updateOrderStatus(orderId, request.getStatus(), request.getNotes());
            if (success) {
                log.info("订单状态更新成功: orderId={}, status={}", orderId, request.getStatus());
                return ResponseEntity.ok(ApiResponse.success(null, "订单状态更新成功"));
            } else {
                log.warn("订单状态更新失败: orderId={}, status={}", orderId, request.getStatus());
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(400, "订单状态更新失败"));
            }

        } catch (Exception e) {
            log.error("更新订单状态失败: orderId={}", orderId, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "订单状态更新失败"));
        }
    }

    /**
     * 取消订单
     * 
     * 通用API，用于取消订单
     * 
     * @param orderId 订单ID
     * @param reason 取消原因
     * @return 取消结果
     */
    @PutMapping("/orders/{orderId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelOrder(
            @PathVariable @NotBlank(message = "订单ID不能为空") String orderId,
            @RequestParam(required = false) String reason) {
        log.info("取消订单: orderId={}, reason={}", orderId, reason);

        try {
            boolean success = orderService.cancelOrder(orderId, reason);
            if (success) {
                log.info("订单取消成功: orderId={}", orderId);
                return ResponseEntity.ok(ApiResponse.success(null, "订单取消成功"));
            } else {
                log.warn("订单取消失败: orderId={}", orderId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(400, "订单取消失败"));
            }

        } catch (Exception e) {
            log.error("取消订单失败: orderId={}", orderId, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "订单取消失败"));
        }
    }

    /**
     * 获取订单统计信息（管理端）
     * 
     * 管理端API，获取指定时间范围内的订单统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单统计信息
     */
    @GetMapping("/admin/orders/stats")
    public ResponseEntity<ApiResponse<OrderStatsResponse>> getOrderStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("获取订单统计: startDate={}, endDate={}", startDate, endDate);

        try {
            OrderService.OrderStats stats = orderService.getOrderStats(startDate, endDate);
            OrderStatsResponse response = OrderStatsResponse.fromStats(stats);

            log.info("获取订单统计成功: totalCount={}, totalAmount={}", 
                    stats.getTotalCount(), stats.getTotalAmount());
            return ResponseEntity.ok(ApiResponse.success(response, "获取订单统计成功"));

        } catch (Exception e) {
            log.error("获取订单统计失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "获取订单统计失败"));
        }
    }

    /**
     * 获取用户订单统计信息
     * 
     * 用户端API，获取指定用户的订单统计
     * 
     * @param userId 用户ID
     * @return 用户订单统计信息
     */
    @GetMapping("/user/{userId}/orders/stats")
    public ResponseEntity<ApiResponse<OrderService.UserOrderStats>> getUserOrderStats(
            @PathVariable @NotBlank(message = "用户ID不能为空") String userId) {
        log.info("获取用户订单统计: userId={}", userId);

        try {
            OrderService.UserOrderStats stats = orderService.getUserOrderStats(userId);
            log.info("获取用户订单统计成功: userId={}, totalOrders={}", 
                    userId, stats.getTotalOrders());
            return ResponseEntity.ok(ApiResponse.success(stats, "获取用户订单统计成功"));

        } catch (Exception e) {
            log.error("获取用户订单统计失败: userId={}", userId, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "获取用户订单统计失败"));
        }
    }
}