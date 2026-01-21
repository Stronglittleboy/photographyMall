package com.mansha.photography.web.config;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * List<String> 类型处理器
 * 用于处理数据库中的 JSON 字符串与 Java List<String> 的转换
 * 
 * @author Kiro
 * @since 2024-12-20
 */
@Slf4j
public class ListTypeHandler extends BaseTypeHandler<List<String>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, JSONUtil.toJsonStr(parameter));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return JSONUtil.toList(json, String.class);
        } catch (Exception e) {
            log.error("JSON解析失败: columnName={}, json={}, error={}", columnName, json, e.getMessage());
            return null;
        }
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return JSONUtil.toList(json, String.class);
        } catch (Exception e) {
            log.error("JSON解析失败: columnIndex={}, json={}, error={}", columnIndex, json, e.getMessage());
            return null;
        }
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        return json == null ? null : JSONUtil.toList(json, String.class);
    }
}