package com.mansha.photography.shared.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * API日志记录切面 - L1入口层全局日志处理
 * 自动记录所有API请求和响应，过滤敏感信息和二进制数据
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Aspect
@Component
@Slf4j
public class ApiLoggingAspect {
    
    /**
     * 定义切点：所有Controller的请求映射方法
     */
    @Pointcut("@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PatchMapping)")
    public void apiEndpoints() {}
    
    /**
     * 环绕通知：记录API调用日志
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("apiEndpoints()")
    public Object logApiCall(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        // 生成请求ID用于追踪
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        
        // 获取HTTP请求信息
        HttpServletRequest request = getCurrentRequest();
        String httpMethod = request != null ? request.getMethod() : "UNKNOWN";
        String requestUri = request != null ? request.getRequestURI() : "UNKNOWN";
        String clientIp = getClientIpAddress(request);
        
        log.info("[{}] API请求开始 - {}#{} {} {} 客户端IP: {}", 
                requestId, className, methodName, httpMethod, requestUri, clientIp);
        
        // 记录请求参数（过滤敏感信息）
        Object[] args = joinPoint.getArgs();
        String filteredArgs = filterSensitiveData(args);
        log.debug("[{}] 请求参数: {}", requestId, filteredArgs);
        
        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录响应信息（过滤二进制数据）
            String filteredResult = filterBinaryData(result);
            log.info("[{}] API请求完成 - 耗时: {}ms, 响应长度: {} 字符", 
                    requestId, duration, filteredResult.length());
            log.debug("[{}] 响应内容: {}", requestId, filteredResult);
            
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[{}] API请求异常 - 耗时: {}ms, 异常类型: {}, 异常信息: {}", 
                     requestId, duration, e.getClass().getSimpleName(), e.getMessage());
            
            // 记录详细异常堆栈（仅在DEBUG级别）
            log.debug("[{}] 异常堆栈:", requestId, e);
            
            throw e;
        }
    }
    
    /**
     * 获取当前HTTP请求
     * @return HTTP请求对象
     */
    private HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            return attributes.getRequest();
        } catch (Exception e) {
            log.debug("无法获取当前HTTP请求", e);
            return null;
        }
    }
    
    /**
     * 获取客户端真实IP地址
     * @param request HTTP请求
     * @return 客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String[] headerNames = {
            "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", 
            "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"
        };
        
        for (String headerName : headerNames) {
            String ip = request.getHeader(headerName);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // 多级代理的情况，取第一个IP
                return ip.split(",")[0].trim();
            }
        }
        
        return request.getRemoteAddr();
    }
    
    /**
     * 过滤敏感数据
     * @param args 方法参数数组
     * @return 过滤后的参数字符串
     */
    private String filterSensitiveData(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        
        return Arrays.stream(args)
                .map(this::filterSingleArgument)
                .collect(Collectors.toList())
                .toString();
    }
    
    /**
     * 过滤单个参数
     * @param arg 参数对象
     * @return 过滤后的参数字符串
     */
    private String filterSingleArgument(Object arg) {
        if (arg == null) {
            return "null";
        }
        
        // 过滤文件上传参数
        if (arg instanceof MultipartFile) {
            MultipartFile file = (MultipartFile) arg;
            return String.format("MultipartFile{name='%s', size=%d bytes, contentType='%s'}", 
                                file.getOriginalFilename(), file.getSize(), file.getContentType());
        }
        
        // 过滤文件数组
        if (arg instanceof MultipartFile[]) {
            MultipartFile[] files = (MultipartFile[]) arg;
            return String.format("MultipartFile[%d files]", files.length);
        }
        
        // 过滤二进制数据
        if (arg instanceof byte[]) {
            byte[] bytes = (byte[]) arg;
            return String.format("byte[%d bytes]", bytes.length);
        }
        
        String argStr = arg.toString();
        
        // 过滤密码字段
        if (containsSensitiveKeywords(argStr)) {
            return "***FILTERED_SENSITIVE_DATA***";
        }
        
        // 限制参数长度
        if (argStr.length() > 500) {
            return argStr.substring(0, 500) + "...[truncated]";
        }
        
        return argStr;
    }
    
    /**
     * 检查是否包含敏感关键词
     * @param str 待检查字符串
     * @return 是否包含敏感信息
     */
    private boolean containsSensitiveKeywords(String str) {
        if (str == null) {
            return false;
        }
        
        String lowerStr = str.toLowerCase();
        String[] sensitiveKeywords = {
            "password", "pwd", "token", "secret", "key", "authorization",
            "密码", "令牌", "秘钥", "认证"
        };
        
        for (String keyword : sensitiveKeywords) {
            if (lowerStr.contains(keyword)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 过滤二进制数据和大型响应
     * @param result 响应结果
     * @return 过滤后的响应字符串
     */
    private String filterBinaryData(Object result) {
        if (result == null) {
            return "null";
        }
        
        // 过滤二进制数据
        if (result instanceof byte[]) {
            byte[] bytes = (byte[]) result;
            return String.format("Binary data (%d bytes)", bytes.length);
        }
        
        // 过滤文件响应
        if (result instanceof MultipartFile) {
            MultipartFile file = (MultipartFile) result;
            return String.format("File response: %s (%d bytes)", 
                                file.getOriginalFilename(), file.getSize());
        }
        
        String resultStr = result.toString();
        
        // 限制响应日志长度，避免日志文件过大
        if (resultStr.length() > 1000) {
            return resultStr.substring(0, 1000) + "...[truncated]";
        }
        
        return resultStr;
    }
}