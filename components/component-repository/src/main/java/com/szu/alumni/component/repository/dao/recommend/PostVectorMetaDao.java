package com.szu.alumni.component.repository.dao.recommend;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.recommend.PostVectorMetaEntity;

import java.util.List;

/**
 * 帖子向量元数据数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostVectorMetaDao extends IService<PostVectorMetaEntity> {

    /**
     * 根据帖子ID查询向量元数据
     * 
     * @param postId 帖子ID
     * @return 向量元数据
     */
    PostVectorMetaEntity getByPostId(Long postId);

    /**
     * 批量查询向量元数据
     * 
     * @param postIds 帖子ID列表
     * @return 向量元数据列表
     */
    List<PostVectorMetaEntity> listByPostIds(List<Long> postIds);

    /**
     * 保存或更新向量元数据
     * 
     * @param postId 帖子ID
     * @param vectorKey 向量key
     * @param tagsHash 标签hash
     * @return 是否成功
     */
    boolean saveOrUpdateMeta(Long postId, String vectorKey, String tagsHash);

    /**
     * 更新向量版本号
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean incrementVersion(Long postId);

    /**
     * 判断向量是否需要更新
     * 
     * @param postId 帖子ID
     * @param currentTagsHash 当前标签hash
     * @return 是否需要更新
     */
    boolean needUpdate(Long postId, String currentTagsHash);
}
