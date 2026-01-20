package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostTemplateConfigEntity;

import java.util.List;

/**
 * 帖子模板配置数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostTemplateConfigDao extends IService<PostTemplateConfigEntity> {

    /**
     * 查询所有模板（按排序号排序）
     * 
     * @return 模板列表
     */
    List<PostTemplateConfigEntity> listAllOrderBySortOrder();

    /**
     * 查询启用的模板（按排序号排序）
     * 
     * @return 启用的模板列表
     */
    List<PostTemplateConfigEntity> listEnabledOrderBySortOrder();

    /**
     * 根据模板编码查询模板
     * 
     * @param templateCode 模板编码
     * @return 模板实体
     */
    PostTemplateConfigEntity getByTemplateCode(String templateCode);

    /**
     * 检查模板编码是否存在
     * 
     * @param templateCode 模板编码
     * @return 是否存在
     */
    boolean existsByTemplateCode(String templateCode);

    /**
     * 检查模板编码是否存在（排除指定ID）
     * 
     * @param templateCode 模板编码
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByTemplateCodeExcludeId(String templateCode, Long excludeId);
}
