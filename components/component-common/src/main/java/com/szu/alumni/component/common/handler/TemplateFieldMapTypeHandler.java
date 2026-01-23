package com.szu.alumni.component.common.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.util.Map;

/**
 * 模板字段Map类型处理器
 * 用于 MyBatis 将 Map<String, TemplateFieldInfo> 和 JSON 字符串之间进行转换
 * 使用 JsonUtil 工具类进行序列化和反序列化
 * 
 * @author SmartAlumniRecord
 */
@MappedTypes({Map.class})
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.LONGVARCHAR})
public class TemplateFieldMapTypeHandler extends JsonListTypeHandler<Map<String, TemplateFieldInfo>> {

    // TypeReference 用于泛型类型转换
    private static final TypeReference<Map<String, TemplateFieldInfo>> TYPE_REFERENCE =
            new TypeReference<Map<String, TemplateFieldInfo>>() {};

    @Override
    protected TypeReference<Map<String, TemplateFieldInfo>> getTypeReference() {
        return TYPE_REFERENCE;
    }
}
