package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldOptionEntity;

import java.util.List;

/**
 * 帖子模板字段选项数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostTemplateFieldOptionDao extends IService<PostTemplateFieldOptionEntity> {

    /**
     * 根据选项分组查询启用的选项列表（按排序号排序）
     * 
     * @param optionGroup 选项分组
     * @return 选项列表
     */
    List<PostTemplateFieldOptionEntity> listEnabledByOptionGroupOrderBySortOrder(String optionGroup);

    /**
     * 批量查询多个选项分组的所有选项（按排序号排序）
     * 用于避免N+1查询问题
     * 
     * @param optionGroups 选项分组列表
     * @return 选项列表
     */
    List<PostTemplateFieldOptionEntity> listEnabledByOptionGroupsOrderBySortOrder(List<String> optionGroups);

    /**
     * 检查选项值是否存在
     * 
     * @param optionGroup 选项分组
     * @param optionValue 选项值
     * @return 是否存在
     */
    boolean existsByOptionGroupAndValue(String optionGroup, String optionValue);

    /**
     * 检查选项值是否存在（排除指定ID）
     * 
     * @param optionGroup 选项分组
     * @param optionValue 选项值
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByOptionGroupAndValueExcludeId(String optionGroup, String optionValue, Long excludeId);

    /**
     * 根据选项分组删除所有选项
     * 
     * @param optionGroup 选项分组
     * @return 删除的数量
     */
    int deleteByOptionGroup(String optionGroup);

    /**
     * 批量删除多个选项分组的所有选项
     * 
     * @param optionGroups 选项分组列表
     * @return 删除的数量
     */
    int deleteByOptionGroups(List<String> optionGroups);
}
