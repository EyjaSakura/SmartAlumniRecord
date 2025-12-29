package com.szu.alumni.component.common.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.framework.base.util.JsonUtil;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 通用的 JSON 列表类型处理器（泛型版本）
 * 用于 MyBatis 将 List<T> 和 JSON 字符串之间进行转换
 * 使用 JsonUtil 工具类进行序列化和反序列化
 * 
 * @param <T> 列表元素类型
 * @author SmartAlumniRecord
 */
public abstract class JsonListTypeHandler<T> extends BaseTypeHandler<T> {

    /**
     * 获取泛型类型引用
     * 子类需要实现此方法以提供具体的类型信息
     * 
     * @return TypeReference 用于泛型类型转换
     */
    protected abstract TypeReference<T> getTypeReference();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, T parameter, JdbcType jdbcType) throws SQLException {
        // 使用 JsonUtil 将对象转换为 JSON 字符串并设置到 PreparedStatement
        String json = JsonUtil.toJson(parameter);
        if (json == null) {
            throw new SQLException("将对象转换为 JSON 失败");
        }
        ps.setString(i, json);
    }

    @Override
    public T getNullableResult(ResultSet rs, String columnName) throws SQLException {
        // 从 ResultSet 读取 JSON 字符串并转换为对象
        return parseJson(rs.getString(columnName));
    }

    @Override
    public T getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        // 从 ResultSet 按索引读取 JSON 字符串并转换为对象
        return parseJson(rs.getString(columnIndex));
    }

    @Override
    public T getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        // 从 CallableStatement 读取 JSON 字符串并转换为对象
        return parseJson(cs.getString(columnIndex));
    }

    /**
     * 解析 JSON 字符串为对象
     * 使用 JsonUtil 工具类进行反序列化
     * 
     * @param json JSON 字符串
     * @return 反序列化后的对象
     * @throws SQLException 解析失败时抛出异常
     */
    private T parseJson(String json) throws SQLException {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        // 使用 JsonUtil 进行反序列化
        T result = JsonUtil.fromJson(json, getTypeReference());
        if (result == null) {
            throw new SQLException("将 JSON 转换为对象失败: " + json);
        }
        return result;
    }
}

