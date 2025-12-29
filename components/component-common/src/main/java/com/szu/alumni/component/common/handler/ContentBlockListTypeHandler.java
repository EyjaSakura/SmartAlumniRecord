package com.szu.alumni.component.common.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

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
public class ContentBlockListTypeHandler extends JsonListTypeHandler<List<ContentBlock>> {

    // TypeReference 用于泛型类型转换
    private static final TypeReference<List<ContentBlock>> TYPE_REFERENCE = new TypeReference<List<ContentBlock>>() {};

    @Override
    protected TypeReference<List<ContentBlock>> getTypeReference() {
        return TYPE_REFERENCE;
    }
}

