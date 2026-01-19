package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldEntity;

import java.util.List;

/**
 * 帖子模板字段数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostTemplateFieldDao extends IService<PostTemplateFieldEntity> {

    /**
     * 根据模板编码查询字段列表（按排序号排序）
     * 
     * @param templateCode 模板编码
     * @return 字段列表
     */
    List<PostTemplateFieldEntity> listByTemplateCodeOrderBySortOrder(String templateCode);

    /**
     * 统计模板下的字段数量
     * 
     * @param templateCode 模板编码
     * @return 字段数量
     */
    long countByTemplateCode(String templateCode);

    /**
     * 检查字段编码是否存在
     * 
     * @param templateCode 模板编码
     * @param fieldCode 字段编码
     * @return 是否存在
     */
    boolean existsByTemplateCodeAndFieldCode(String templateCode, String fieldCode);

    /**
     * 检查字段编码是否存在（排除指定ID）
     * 
     * @param templateCode 模板编码
     * @param fieldCode 字段编码
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByTemplateCodeAndFieldCodeExcludeId(String templateCode, String fieldCode, Long excludeId);
}
