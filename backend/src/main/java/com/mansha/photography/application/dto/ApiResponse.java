package com.mansha.photography.application.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 统一API响应格式 - L2协调层原子API文档
 * 提供标准化的API响应结构，确保前端能够统一处理响应数据
 * 
 * @param <T> 响应数据类型
 * @author Kiro
 * @since 2024-12-20
 */
@Data
public class ApiResponse<T> {
    
    /**
     * 响应是否成功
     */
    private boolean success;
    
    /**
     * 响应状态码
     */
    private int code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 响应时间戳
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    
    /**
     * 私有构造函数
     */
    private ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * 成功响应（带数据和消息）
     * 
     * @param data 响应数据
     * @param message 响应消息
     * @param <T> 数据类型
     * @return API响应对象
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.code = 200;
        response.message = message;
        response.data = data;
        return response;
    }
    
    /**
     * 成功响应（仅带数据）
     * 
     * @param data 响应数据
     * @param <T> 数据类型
     * @return API响应对象
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "操作成功");
    }
    
    /**
     * 成功响应（仅带消息）
     * 
     * @param message 响应消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> success(String message) {
        return success(null, message);
    }
    
    /**
     * 错误响应（带状态码和消息）
     * 
     * @param code 错误状态码
     * @param message 错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> error(int code, String message) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.success = false;
        response.code = code;
        response.message = message;
        response.data = null;
        return response;
    }
    
    /**
     * 错误响应（仅带消息，默认状态码400）
     * 
     * @param message 错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> error(String message) {
        return error(400, message);
    }
    
    /**
     * 参数验证错误响应
     * 
     * @param message 验证错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> validationError(String message) {
        return error(422, message);
    }
    
    /**
     * 未授权错误响应
     * 
     * @param message 错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> unauthorized(String message) {
        return error(401, message);
    }
    
    /**
     * 禁止访问错误响应
     * 
     * @param message 错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> forbidden(String message) {
        return error(403, message);
    }
    
    /**
     * 资源未找到错误响应
     * 
     * @param message 错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> notFound(String message) {
        return error(404, message);
    }
    
    /**
     * 服务器内部错误响应
     * 
     * @param message 错误消息
     * @return API响应对象
     */
    public static <Object> ApiResponse<Object> serverError(String message) {
        return error(500, message);
    }
}