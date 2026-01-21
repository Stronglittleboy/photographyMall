package com.mansha.photography.web.controller;

import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.infrastructure.persistence.entity.Appointment;
import com.mansha.photography.application.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 用户相关控制器
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
public class UserController {

    private final AppointmentService appointmentService;

    /**
     * 获取用户预约列表 (GET /api/v1/user/appointments)
     * 
     * 根据用户ID查询该用户的所有预约记录，按预约时间倒序排列
     * 注意: 在实际应用中，用户ID应该从JWT token中获取，这里暂时使用请求参数
     * 
     * @param userId 用户ID (从请求参数获取，实际应从JWT token获取)
     * @return 用户预约列表
     */
    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<Appointment>>> getUserAppointments(
            @RequestParam @NotBlank(message = "用户ID不能为空") String userId) {
        log.info("查询用户预约列表: userId={}", userId);
        
        try {
            Long userIdLong = Long.parseLong(userId);
            List<Appointment> appointments = appointmentService.getAppointmentsByUserId(userIdLong);
            log.info("查询到用户预约记录数量: {}", appointments.size());
            
            return ResponseEntity.ok(ApiResponse.success(appointments, "获取用户预约列表成功"));
        } catch (Exception e) {
            log.error("查询用户预约列表异常: userId={}", userId, e);
            return ResponseEntity.ok(ApiResponse.error("查询失败，请稍后重试"));
        }
    }
}