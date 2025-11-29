package com.szu.alumni.component.common.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.framework.base.util.JsonUtil;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * ContentBlock列表类型处理器
 * 用于 MyBatis 将 List<ContentBlock> 和 JSON 字符串之间进行转换
 * 使用 JsonUtil 工具类进行序列化和反序列化
 * 
 * @author SmartAlumniRecord
 */
@MappedTypes({List.class})
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.LONGVARCHAR})
public class ContentBlockListTypeHandler extends BaseTypeHandler<List<ContentBlock>> {

    // TypeReference 用于泛型类型转换
    private static final TypeReference<List<ContentBlock>> TYPE_REFERENCE = new TypeReference<List<ContentBlock>>() {};

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<ContentBlock> parameter, JdbcType jdbcType) throws SQLException {
        // 使用 JsonUtil 将 List<ContentBlock> 转换为 JSON 字符串并设置到 PreparedStatement
        String json = JsonUtil.toJson(parameter);
        if (json == null) {
            throw new SQLException("将 ContentBlock 列表转换为 JSON 失败");
        }
        ps.setString(i, json);
    }

    @Override
    public List<ContentBlock> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        // 从 ResultSet 读取 JSON 字符串并转换为 List<ContentBlock>
        return parseJson(rs.getString(columnName));
    }

    @Override
    public List<ContentBlock> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        // 从 ResultSet 按索引读取 JSON 字符串并转换为 List<ContentBlock>
        return parseJson(rs.getString(columnIndex));
    }

    @Override
    public List<ContentBlock> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        // 从 CallableStatement 读取 JSON 字符串并转换为 List<ContentBlock>
        return parseJson(cs.getString(columnIndex));
    }

    /**
     * 解析 JSON 字符串为 List<ContentBlock>
     * 使用 JsonUtil 工具类进行反序列化
     * 
     * @param json JSON 字符串
     * @return ContentBlock 列表
     * @throws SQLException 解析失败时抛出异常
     */
    private List<ContentBlock> parseJson(String json) throws SQLException {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        // 使用 JsonUtil 进行反序列化
        List<ContentBlock> result = JsonUtil.fromJson(json, TYPE_REFERENCE);
        if (result == null) {
            throw new SQLException("将 JSON 转换为 ContentBlock 列表失败: " + json);
        }
        return result;
    }
}

