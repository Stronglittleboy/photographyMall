package com.mansha.photography.shared.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import cn.hutool.core.util.StrUtil;

/**
 * URL工具类 - L4原子层功能原子
 * 统一处理文件URL生成，避免前端重复拼接
 * 
 * @author Kiro
 * @since 2026-01-06
 */
@Slf4j
@Component
public class UrlUtil {

    /** 文件服务基础URL */
    @Value("${app.file.base-url:http://localhost:8080}")
    private String fileBaseUrl;

    /**
     * 生成完整的文件访问URL
     * 
     * @param fileId 文件ID
     * @return 完整的文件访问URL
     */
    public String buildFileViewUrl(Long fileId) {
        if (fileId == null) {
            log.warn("文件ID为空，返回默认占位符URL");
            return buildPlaceholderUrl();
        }
        
        String url = fileBaseUrl + "/api/v1/files/" + fileId + "/view";
        log.debug("生成文件访问URL: fileId={}, url={}", fileId, url);
        return url;
    }

    /**
     * 生成完整的文件访问URL（字符串ID）
     * 
     * @param fileId 文件ID字符串
     * @return 完整的文件访问URL
     */
    public String buildFileViewUrl(String fileId) {
        if (StrUtil.isBlank(fileId)) {
            log.warn("文件ID为空，返回默认占位符URL");
            return buildPlaceholderUrl();
        }
        
        try {
            Long id = Long.parseLong(fileId);
            return buildFileViewUrl(id);
        } catch (NumberFormatException e) {
            log.warn("文件ID格式错误: {}", fileId);
            return buildPlaceholderUrl();
        }
    }

    /**
     * 处理相对路径，转换为完整URL
     * 兼容现有的相对路径格式
     * 
     * @param relativePath 相对路径，如 "/api/v1/files/123/view"
     * @return 完整的文件访问URL
     */
    public String buildFullUrl(String relativePath) {
        if (StrUtil.isBlank(relativePath)) {
            log.warn("相对路径为空，返回默认占位符URL");
            return buildPlaceholderUrl();
        }
        
        // 如果已经是完整URL，直接返回
        if (relativePath.startsWith("http://") || relativePath.startsWith("https://")) {
            return relativePath;
        }
        
        // 确保路径以/开头
        String path = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        String url = fileBaseUrl + path;
        
        log.debug("转换相对路径为完整URL: relativePath={}, url={}", relativePath, url);
        return url;
    }

    /**
     * 生成占位符图片URL
     * 
     * @return 占位符图片URL
     */
    public String buildPlaceholderUrl() {
        return fileBaseUrl + "/api/v1/files/placeholder/view";
    }

    /**
     * 批量处理URL列表
     * 
     * @param relativePaths 相对路径列表
     * @return 完整URL列表
     */
    public java.util.List<String> buildFullUrls(java.util.List<String> relativePaths) {
        if (relativePaths == null || relativePaths.isEmpty()) {
            log.debug("相对路径列表为空，返回空列表");
            return new java.util.ArrayList<>();
        }
        
        return relativePaths.stream()
                .map(this::buildFullUrl)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取当前配置的基础URL
     * 
     * @return 文件服务基础URL
     */
    public String getFileBaseUrl() {
        return fileBaseUrl;
    }

    /**
     * 检查URL是否为完整URL
     * 
     * @param url URL字符串
     * @return 是否为完整URL
     */
    public boolean isFullUrl(String url) {
        return StrUtil.isNotBlank(url) && 
               (url.startsWith("http://") || url.startsWith("https://"));
    }

    /**
     * 从完整URL中提取文件ID
     * 
     * @param fullUrl 完整URL
     * @return 文件ID，如果提取失败返回null
     */
    public Long extractFileId(String fullUrl) {
        if (StrUtil.isBlank(fullUrl)) {
            return null;
        }
        
        try {
            // 匹配 /api/v1/files/{id}/view 模式
            String pattern = "/api/v1/files/(\\d+)/view";
            java.util.regex.Pattern regex = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher matcher = regex.matcher(fullUrl);
            
            if (matcher.find()) {
                return Long.parseLong(matcher.group(1));
            }
        } catch (Exception e) {
            log.warn("从URL提取文件ID失败: url={}", fullUrl, e);
        }
        
        return null;
    }
}