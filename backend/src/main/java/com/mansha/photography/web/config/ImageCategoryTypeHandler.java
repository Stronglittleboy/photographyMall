package com.mansha.photography.web.config;

import com.mansha.photography.infrastructure.persistence.entity.ImageResource.ImageCategory;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ImageCategory 枚举类型处理器
 * 用于处理数据库中的枚举字符串与 Java ImageCategory 枚举的转换
 * 
 * @author Kiro
 * @since 2026-01-05
 */
@Slf4j
@MappedTypes(ImageCategory.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class ImageCategoryTypeHandler extends BaseTypeHandler<ImageCategory> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, ImageCategory parameter, JdbcType jdbcType) throws SQLException {
        // 存储到数据库时使用code值
        ps.setString(i, parameter.getCode());
    }

    @Override
    public ImageCategory getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String code = rs.getString(columnName);
        return getImageCategoryByCode(code);
    }

    @Override
    public ImageCategory getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String code = rs.getString(columnIndex);
        return getImageCategoryByCode(code);
    }

    @Override
    public ImageCategory getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String code = cs.getString(columnIndex);
        return getImageCategoryByCode(code);
    }

    /**
     * 根据code值获取对应的ImageCategory枚举
     * 
     * @param code 数据库中存储的code值
     * @return 对应的ImageCategory枚举，如果未找到则返回null
     */
    private ImageCategory getImageCategoryByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        
        try {
            // 遍历所有枚举值，通过code匹配
            for (ImageCategory category : ImageCategory.values()) {
                if (category.getCode().equals(code)) {
                    return category;
                }
            }
            
            log.warn("未找到对应的ImageCategory枚举: code={}", code);
            return null;
            
        } catch (Exception e) {
            log.error("ImageCategory枚举转换异常: code={}", code, e);
            return null;
        }
    }
}