package com.mansha.photography.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.application.dto.CreateAppointmentRequest;
import com.mansha.photography.infrastructure.persistence.entity.Appointment;
import com.mansha.photography.application.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约管理控制器
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Validated
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * 创建预约
     */
    @PostMapping
    public ApiResponse<Appointment> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        log.info("创建预约请求: {}", request);
        
        try {
            // 检查时间冲突
            if (appointmentService.hasTimeConflict(request.getAppointmentTime(), request.getDuration())) {
                return ApiResponse.error("该时间段已被预约，请选择其他时间");
            }
            
            // 构建预约对象
            Appointment appointment = new Appointment();
            appointment.setUserId(request.getUserId()); // 可以为null
            appointment.setShopId(request.getShopId()); // 可以为null
            appointment.setServiceType(request.getServiceType());
            appointment.setAppointmentTime(request.getAppointmentTime());
            appointment.setDuration(request.getDuration());
            appointment.setCustomerName(request.getCustomerName());
            appointment.setCustomerPhone(request.getCustomerPhone());
            appointment.setNotes(request.getNotes());
            appointment.setStatus(Appointment.AppointmentStatus.PENDING);
            
            // 创建预约
            Appointment created = appointmentService.createAppointment(appointment);
            
            return ApiResponse.success(created, "预约创建成功");
        } catch (IllegalArgumentException e) {
            log.warn("预约创建失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("预约创建异常", e);
            return ApiResponse.error("预约创建失败，请稍后重试");
        }
    }

    /**
     * 根据预约号获取预约详情
     */
    @GetMapping("/{appointmentNo}")
    public ApiResponse<Appointment> getAppointmentByNo(@PathVariable String appointmentNo) {
        log.info("查询预约详情: {}", appointmentNo);
        
        try {
            Appointment appointment = appointmentService.getAppointmentByNo(appointmentNo);
            if (appointment == null) {
                return ApiResponse.error("预约不存在");
            }
            return ApiResponse.success(appointment);
        } catch (Exception e) {
            log.error("查询预约详情异常", e);
            return ApiResponse.error("查询失败，请稍后重试");
        }
    }

    /**
     * 根据用户ID获取预约列表
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<List<Appointment>> getUserAppointments(@PathVariable String userId) {
        log.info("查询用户预约列表: {}", userId);
        
        try {
            Long userIdLong = Long.parseLong(userId);
            List<Appointment> appointments = appointmentService.getAppointmentsByUserId(userIdLong);
            return ApiResponse.success(appointments);
        } catch (Exception e) {
            log.error("查询用户预约列表异常", e);
            return ApiResponse.error("查询失败，请稍后重试");
        }
    }

    /**
     * 获取可用时间段
     */
    @GetMapping("/available-slots")
    public ApiResponse<List<String>> getAvailableTimeSlots(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(defaultValue = "60") Integer duration) {
        log.info("查询可用时间段: date={}, duration={}", date, duration);
        
        try {
            List<String> timeSlots = appointmentService.getAvailableTimeSlots(date, duration);
            return ApiResponse.success(timeSlots);
        } catch (Exception e) {
            log.error("查询可用时间段异常", e);
            return ApiResponse.error("查询失败，请稍后重试");
        }
    }

    /**
     * 更新预约状态 (管理员接口)
     */
    @PutMapping("/{appointmentId}/status")
    public ApiResponse<Boolean> updateAppointmentStatus(
            @PathVariable String appointmentId,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        log.info("更新预约状态: appointmentId={}, status={}, notes={}", appointmentId, status, notes);
        
        try {
            boolean result = appointmentService.updateAppointmentStatus(appointmentId, status, notes);
            if (result) {
                return ApiResponse.success(true, "状态更新成功");
            } else {
                return ApiResponse.error("状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("状态更新失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("状态更新异常", e);
            return ApiResponse.error("状态更新失败，请稍后重试");
        }
    }

    /**
     * 取消预约
     */
    @PutMapping("/{appointmentId}/cancel")
    public ApiResponse<Boolean> cancelAppointment(
            @PathVariable String appointmentId,
            @RequestParam(required = false) String reason) {
        log.info("取消预约: appointmentId={}, reason={}", appointmentId, reason);
        
        try {
            boolean result = appointmentService.cancelAppointment(appointmentId, reason);
            if (result) {
                return ApiResponse.success(true, "预约取消成功");
            } else {
                return ApiResponse.error("预约取消失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("预约取消失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("预约取消异常", e);
            return ApiResponse.error("预约取消失败，请稍后重试");
        }
    }

    /**
     * 分页查询预约 (管理员接口)
     */
    @GetMapping("/admin/list")
    public ApiResponse<IPage<Appointment>> getAppointmentsPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        log.info("分页查询预约: page={}, size={}, status={}, date={}", page, size, status, date);
        
        try {
            IPage<Appointment> result = appointmentService.getAppointmentsPage(page, size, status, date, startDate, endDate);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("分页查询预约异常", e);
            return ApiResponse.error("查询失败，请稍后重试");
        }
    }

    /**
     * 获取预约统计 (管理员接口)
     */
    @GetMapping("/admin/stats")
    public ApiResponse<AppointmentService.AppointmentStats> getAppointmentStats(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        log.info("获取预约统计: startDate={}, endDate={}", startDate, endDate);
        
        try {
            AppointmentService.AppointmentStats stats = appointmentService.getAppointmentStats(startDate, endDate);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            log.error("获取预约统计异常", e);
            return ApiResponse.error("查询失败，请稍后重试");
        }
    }

    /**
     * 获取预约日历 (管理员接口)
     */
    @GetMapping("/admin/calendar")
    public ApiResponse<Map<String, List<AppointmentService.AppointmentCalendarItem>>> getAppointmentCalendar(
            @RequestParam int year,
            @RequestParam int month) {
        log.info("获取预约日历: year={}, month={}", year, month);
        
        try {
            Map<String, List<AppointmentService.AppointmentCalendarItem>> calendar = 
                appointmentService.getAppointmentCalendar(year, month);
            return ApiResponse.success(calendar);
        } catch (Exception e) {
            log.error("获取预约日历异常", e);
            return ApiResponse.error("查询失败，请稍后重试");
        }
    }
}