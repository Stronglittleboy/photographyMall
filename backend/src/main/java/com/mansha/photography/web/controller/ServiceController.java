package com.mansha.photography.web.controller;

import com.mansha.photography.application.dto.ApiResponse;
import com.mansha.photography.application.dto.CreateAppointmentRequest;
import com.mansha.photography.application.dto.ServiceItemDTO;
import com.mansha.photography.infrastructure.persistence.entity.Appointment;
import com.mansha.photography.infrastructure.persistence.entity.ServiceCategory;
import com.mansha.photography.infrastructure.persistence.entity.ServiceItem;
import com.mansha.photography.application.service.AppointmentService;
import com.mansha.photography.application.service.ServiceItemService;
import com.mansha.photography.application.service.ServiceCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 服务相关Controller
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
public class ServiceController {

    private final ServiceItemService serviceItemService;
    private final ServiceCategoryService serviceCategoryService;
    private final AppointmentService appointmentService;

    /**
     * 获取所有服务项目列表
     */
    @GetMapping("")
    public ResponseEntity<ApiResponse<List<ServiceItem>>> getAllServices() {
        log.info("获取所有服务项目列表");
        
        try {
            List<ServiceItem> services = serviceItemService.getAllServiceItems();
            return ResponseEntity.ok(ApiResponse.success(services, "获取服务项目成功"));
        } catch (Exception e) {
            log.error("获取服务项目列表失败", e);
            // 返回默认服务数据
            List<ServiceItem> defaultServices = createDefaultServices();
            return ResponseEntity.ok(ApiResponse.success(defaultServices, "获取服务项目成功（默认数据）"));
        }
    }

    /**
     * 批量更新服务项目列表（管理端）
     * 
     * 批量更新服务项目，支持新增、修改、删除操作
     * 
     * @param servicesRequest 服务项目列表更新请求
     * @return 更新结果
     */
    @PutMapping("")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ServiceItem>>> updateServices(
            @Valid @RequestBody Map<String, List<ServiceItem>> servicesRequest) {
        
        List<ServiceItem> services = servicesRequest.get("services");
        log.info("批量更新服务项目: 数量={}", services != null ? services.size() : 0);
        
        try {
            if (services == null || services.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务项目列表不能为空"));
            }
            
            boolean success = serviceItemService.updateServiceItemsBatch(services);
            
            if (success) {
                log.info("服务项目批量更新成功: 数量={}", services.size());
                return ResponseEntity.ok(ApiResponse.success(services, "服务项目保存成功"));
            } else {
                log.warn("服务项目批量更新失败");
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("服务项目保存失败"));
            }
            
        } catch (IllegalArgumentException e) {
            log.warn("服务项目批量更新参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("参数验证失败: " + e.getMessage()));
        } catch (Exception e) {
            log.error("批量更新服务项目异常", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统异常，请稍后重试"));
        }
    }
    @GetMapping("/discount-items")
    public ResponseEntity<ApiResponse<List<ServiceItem>>> getDiscounts() {
        log.info("获取优惠信息请求");
        
        try {
            List<ServiceItem> discounts = serviceItemService.getDiscountItems();
            return ResponseEntity.ok(ApiResponse.success(discounts, "获取优惠信息成功"));
        } catch (Exception e) {
            log.error("获取优惠信息失败", e);
            // 返回默认优惠数据
            List<ServiceItem> defaultDiscounts = createDefaultDiscounts();
            return ResponseEntity.ok(ApiResponse.success(defaultDiscounts, "获取优惠信息成功（默认数据）"));
        }
    }

    /**
     * 获取服务分类（用于小程序展示）
     */
    @GetMapping("/service-categories")
    public ResponseEntity<ApiResponse<List<ServiceCategory>>> getCategories() {
        log.info("获取商品分类请求");
        
        try {
            List<ServiceCategory> categories = serviceCategoryService.getActiveCategories();
            return ResponseEntity.ok(ApiResponse.success(categories, "获取商品分类成功"));
        } catch (Exception e) {
            log.error("获取商品分类失败", e);
            // 返回默认分类数据
            List<ServiceCategory> defaultCategories = createDefaultCategories();
            return ResponseEntity.ok(ApiResponse.success(defaultCategories, "获取商品分类成功（默认数据）"));
        }
    }

    /**
     * 获取预约服务
     */
    @GetMapping("/booking")
    public ResponseEntity<ApiResponse<List<ServiceItem>>> getBookingServices() {
        log.info("获取预约服务请求");
        
        try {
            List<ServiceItem> services = serviceItemService.getActiveServiceItems();
            return ResponseEntity.ok(ApiResponse.success(services, "获取预约服务成功"));
        } catch (Exception e) {
            log.error("获取预约服务失败", e);
            // 返回默认服务数据
            List<ServiceItem> defaultServices = createDefaultServices();
            return ResponseEntity.ok(ApiResponse.success(defaultServices, "获取预约服务成功（默认数据）"));
        }
    }

    /**
     * 获取用户预约列表 (GET /api/v1/user/appointments)
     * 
     * 根据用户ID查询该用户的所有预约记录，按预约时间倒序排列
     * 
     * @param userId 用户ID（从请求参数或Token中获取）
     * @return 用户的预约列表
     */
    @GetMapping("/user/appointments")
    public ResponseEntity<ApiResponse<List<Appointment>>> getUserAppointments(
            @RequestParam(required = false) String userId) {
        log.info("查询用户预约列表请求: userId={}", userId);
        
        try {
            // 如果没有提供userId，可以从JWT Token中获取（这里暂时使用参数）
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("用户ID为空，无法查询预约列表");
                return ResponseEntity.ok(ApiResponse.error("用户ID不能为空"));
            }
            
            // 转换用户ID为Long类型
            Long userIdLong;
            try {
                userIdLong = Long.parseLong(userId);
            } catch (NumberFormatException e) {
                log.warn("用户ID格式错误: {}", userId);
                return ResponseEntity.ok(ApiResponse.error("用户ID格式错误"));
            }
            
            // 查询用户预约列表
            List<Appointment> appointments = appointmentService.getAppointmentsByUserId(userIdLong);
            
            log.info("查询用户预约列表成功: userId={}, 预约数量={}", userId, appointments.size());
            return ResponseEntity.ok(ApiResponse.success(appointments, "查询预约列表成功"));
            
        } catch (Exception e) {
            log.error("查询用户预约列表异常: userId={}", userId, e);
            return ResponseEntity.ok(ApiResponse.error("查询预约列表失败，请稍后重试"));
        }
    }

    /**
     * 创建预约 (POST /api/v1/services/booking)
     * 
     * 实现预约创建功能，包含时间冲突检测和预约号自动生成
     * 
     * @param request 预约创建请求
     * @return 创建的预约信息
     */
    @PostMapping("/booking")
    public ResponseEntity<ApiResponse<Appointment>> createBooking(@Valid @RequestBody CreateAppointmentRequest request) {
        log.info("创建预约请求: 客户={}, 服务类型={}, 预约时间={}", 
                request.getCustomerName(), request.getServiceType(), request.getAppointmentTime());
        
        try {
            // 检查时间冲突 - 防止重复预约
            if (appointmentService.hasTimeConflict(request.getAppointmentTime(), request.getDuration())) {
                log.warn("预约时间冲突: {}", request.getAppointmentTime());
                return ResponseEntity.ok(ApiResponse.error("该时间段已被预约，请选择其他时间"));
            }
            
            // 构建预约对象
            Appointment appointment = new Appointment();
            appointment.setUserId(request.getUserId());
            appointment.setShopId(request.getShopId() != null ? request.getShopId() : 1L); // 默认店铺ID为1
            appointment.setServiceType(request.getServiceType());
            appointment.setAppointmentTime(request.getAppointmentTime());
            appointment.setDuration(request.getDuration());
            appointment.setCustomerName(request.getCustomerName());
            appointment.setCustomerPhone(request.getCustomerPhone());
            appointment.setNotes(request.getNotes());
            appointment.setStatus(Appointment.AppointmentStatus.PENDING);
            
            // 创建预约 - 自动生成预约号
            Appointment created = appointmentService.createAppointment(appointment);
            
            log.info("预约创建成功: 预约号={}, 客户={}", created.getAppointmentNo(), created.getCustomerName());
            return ResponseEntity.ok(ApiResponse.success(created, "预约创建成功"));
            
        } catch (IllegalArgumentException e) {
            log.warn("预约创建失败 - 参数错误: {}", e.getMessage());
            return ResponseEntity.ok(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("预约创建异常", e);
            return ResponseEntity.ok(ApiResponse.error("预约创建失败，请稍后重试"));
        }
    }

    /**
     * 获取服务详情
     */
    @GetMapping("/booking/{id}")
    public ResponseEntity<ApiResponse<ServiceItem>> getServiceDetail(@PathVariable String id) {
        log.info("获取服务详情请求: {}", id);
        
        try {
            ServiceItem service = serviceItemService.getById(id);
            if (service != null) {
                return ResponseEntity.ok(ApiResponse.success(service, "获取服务详情成功"));
            } else {
                return ResponseEntity.ok(ApiResponse.error("服务不存在"));
            }
        } catch (Exception e) {
            log.error("获取服务详情失败", e);
            return ResponseEntity.ok(ApiResponse.error("获取服务详情失败"));
        }
    }
    
    /**
     * 创建默认优惠数据
     */
    private List<ServiceItem> createDefaultDiscounts() {
        List<ServiceItem> discounts = new ArrayList<>();
        
        ServiceItem discount1 = new ServiceItem();
        discount1.setId(1L);
        discount1.setName("经典四套主题婚纱摄影");
        discount1.setDescription("拍摄尽早预约档期，并制定拍摄...");
        discount1.setPrice(new BigDecimal("4988"));
        discount1.setOriginalPrice(new BigDecimal("19600"));
        discount1.setValidTime("全时段可用");
        discount1.setImageUrl("/img/微信图片_20251218140941_185_1433.jpg");
        discounts.add(discount1);
        
        ServiceItem discount2 = new ServiceItem();
        discount2.setId(2L);
        discount2.setName("肖像形象摄影");
        discount2.setDescription("拍摄前沟通拍摄要求，提前阐述...");
        discount2.setPrice(new BigDecimal("300"));
        discount2.setOriginalPrice(new BigDecimal("800"));
        discount2.setValidTime("全时段可用");
        discount2.setImageUrl("/img/微信图片_20251218140942_186_1433.jpg");
        discounts.add(discount2);
        
        return discounts;
    }
    
    /**
     * 创建默认分类数据
     */
    private List<ServiceCategory> createDefaultCategories() {
        List<ServiceCategory> categories = new ArrayList<>();
        
        ServiceCategory category1 = new ServiceCategory();
        category1.setId(1L);
        category1.setName("经典婚纱摄影");
        category1.setDescription("专业婚纱摄影服务");
        categories.add(category1);
        
        ServiceCategory category2 = new ServiceCategory();
        category2.setId(2L);
        category2.setName("个人写真");
        category2.setDescription("个人艺术写真拍摄");
        categories.add(category2);
        
        return categories;
    }
    
    /**
     * 创建默认服务数据
     */
    private List<ServiceItem> createDefaultServices() {
        List<ServiceItem> services = new ArrayList<>();
        
        ServiceItem service1 = new ServiceItem();
        service1.setId(1L);
        service1.setName("通用证件快照");
        service1.setDescription("拍摄尽早预约，提出拍摄要求");
        service1.setPrice(new BigDecimal("40"));
        service1.setDuration(30);
        service1.setValidTime("全时段可用");
        service1.setImageUrl("/img/微信图片_20251218140955_194_1433.jpg");
        services.add(service1);
        
        ServiceItem service2 = new ServiceItem();
        service2.setId(2L);
        service2.setName("主题婚纱摄影");
        service2.setDescription("多套主题婚纱拍摄");
        service2.setPrice(new BigDecimal("3988"));
        service2.setDuration(360);
        service2.setValidTime("全时段可用");
        service2.setImageUrl("/img/微信图片_20251218141003_197_1433.jpg");
        services.add(service2);
        
        return services;
    }
}