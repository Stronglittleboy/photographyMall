package com.mansha.photography.shared.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * 图片处理工具类 - L4原子层功能原子
 * 提供图片压缩、格式转换、尺寸调整等功能
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
public class ImageUtil {

    /**
     * 压缩图片到指定大小
     * 
     * @param file 原始图片文件
     * @param maxWidth 最大宽度
     * @param maxHeight 最大高度
     * @param quality 压缩质量 (0.0-1.0)
     * @return 压缩后的图片字节数组
     * @throws IOException 图片处理异常
     */
    public static byte[] compressImage(MultipartFile file, int maxWidth, int maxHeight, float quality) throws IOException {
        log.debug("开始压缩图片: originalName={}, maxWidth={}, maxHeight={}, quality={}", 
                file.getOriginalFilename(), maxWidth, maxHeight, quality);
        
        // 读取原始图片
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new IOException("无法读取图片文件");
        }
        
        // 计算压缩后的尺寸
        Dimension newSize = calculateNewSize(originalImage.getWidth(), originalImage.getHeight(), maxWidth, maxHeight);
        
        // 创建压缩后的图片
        BufferedImage compressedImage = new BufferedImage(
                (int) newSize.getWidth(), 
                (int) newSize.getHeight(), 
                BufferedImage.TYPE_INT_RGB
        );
        
        // 使用高质量的图片缩放算法
        Graphics2D g2d = compressedImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.drawImage(originalImage, 0, 0, (int) newSize.getWidth(), (int) newSize.getHeight(), null);
        g2d.dispose();
        
        // 输出压缩后的图片
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(compressedImage, "jpg", outputStream);
        
        byte[] compressedBytes = outputStream.toByteArray();
        log.debug("图片压缩完成: 原始大小={}KB, 压缩后大小={}KB, 压缩比={}", 
                file.getSize() / 1024, compressedBytes.length / 1024, 
                String.format("%.1f%%", (1 - (double) compressedBytes.length / file.getSize()) * 100));
        
        return compressedBytes;
    }

    /**
     * 根据分类获取压缩参数
     * 
     * @param category 图片分类
     * @return 压缩参数数组 [maxWidth, maxHeight]
     */
    public static int[] getCompressionParams(String category) {
        switch (category.toUpperCase()) {
            case "SHOP_CAROUSEL":
                return new int[]{1200, 800}; // 轮播图：高质量，大尺寸
            case "SHOP_LOGO":
                return new int[]{300, 300}; // Logo：中等质量，小尺寸
            case "SERVICE_ICON":
                return new int[]{200, 200}; // 服务图标：中等质量，小尺寸
            case "SERVICE_IMAGE":
                return new int[]{800, 600}; // 服务图片：高质量，中等尺寸
            case "USER_AVATAR":
                return new int[]{200, 200}; // 用户头像：中等质量，小尺寸
            default:
                return new int[]{600, 400}; // 默认参数
        }
    }

    /**
     * 获取压缩质量
     * 
     * @param category 图片分类
     * @return 压缩质量 (0.0-1.0)
     */
    public static float getCompressionQuality(String category) {
        switch (category.toUpperCase()) {
            case "SHOP_CAROUSEL":
                return 0.9f; // 轮播图：高质量
            case "SHOP_LOGO":
                return 0.8f; // Logo：高质量
            case "SERVICE_ICON":
                return 0.7f; // 服务图标：中等质量
            case "SERVICE_IMAGE":
                return 0.8f; // 服务图片：高质量
            case "USER_AVATAR":
                return 0.7f; // 用户头像：中等质量
            default:
                return 0.8f; // 默认质量
        }
    }

    /**
     * 计算新的图片尺寸（保持宽高比）
     * 
     * @param originalWidth 原始宽度
     * @param originalHeight 原始高度
     * @param maxWidth 最大宽度
     * @param maxHeight 最大高度
     * @return 新的尺寸
     */
    private static Dimension calculateNewSize(int originalWidth, int originalHeight, int maxWidth, int maxHeight) {
        double widthRatio = (double) maxWidth / originalWidth;
        double heightRatio = (double) maxHeight / originalHeight;
        double ratio = Math.min(widthRatio, heightRatio);
        
        // 如果原图尺寸已经小于最大尺寸，则不进行缩放
        if (ratio >= 1.0) {
            return new Dimension(originalWidth, originalHeight);
        }
        
        int newWidth = (int) (originalWidth * ratio);
        int newHeight = (int) (originalHeight * ratio);
        
        return new Dimension(newWidth, newHeight);
    }

    /**
     * 验证图片文件格式
     * 
     * @param file 图片文件
     * @return 是否为有效的图片格式
     */
    public static boolean isValidImageFormat(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }
        
        return contentType.equals("image/jpeg") ||
               contentType.equals("image/png") ||
               contentType.equals("image/webp") ||
               contentType.equals("image/gif");
    }

    /**
     * 获取图片的实际尺寸
     * 
     * @param file 图片文件
     * @return 图片尺寸 [width, height]
     * @throws IOException 读取图片异常
     */
    public static int[] getImageDimensions(MultipartFile file) throws IOException {
        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new IOException("无法读取图片文件");
        }
        return new int[]{image.getWidth(), image.getHeight()};
    }

    /**
     * 格式化文件大小显示
     * 
     * @param bytes 文件大小（字节）
     * @return 格式化后的文件大小字符串
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }
}