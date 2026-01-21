package com.mansha.photography.web.config;

import com.mansha.photography.infrastructure.persistence.entity.Discount;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 优惠类型枚举处理器
 * 处理数据库字符串与Java枚举之间的转换
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@MappedTypes(Discount.DiscountType.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class DiscountTypeHandler extends BaseTypeHandler<Discount.DiscountType> {

    /**
     * 设置参数到PreparedStatement
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Discount.DiscountType parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    /**
     * 从ResultSet获取结果
     */
    @Override
    public Discount.DiscountType getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String code = rs.getString(columnName);
        return code == null ? null : Discount.DiscountType.fromCode(code);
    }

    /**
     * 从ResultSet获取结果（通过列索引）
     */
    @Override
    public Discount.DiscountType getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String code = rs.getString(columnIndex);
        return code == null ? null : Discount.DiscountType.fromCode(code);
    }

    /**
     * 从CallableStatement获取结果
     */
    @Override
    public Discount.DiscountType getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String code = cs.getString(columnIndex);
        return code == null ? null : Discount.DiscountType.fromCode(code);
    }
}