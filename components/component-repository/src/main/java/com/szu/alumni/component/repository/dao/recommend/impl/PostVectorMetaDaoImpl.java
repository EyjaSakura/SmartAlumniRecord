package com.szu.alumni.component.repository.dao.recommend.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.recommend.PostVectorMetaEntity;
import com.szu.alumni.component.repository.dao.recommend.PostVectorMetaDao;
import com.szu.alumni.component.repository.mapper.PostVectorMetaMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 帖子向量元数据数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class PostVectorMetaDaoImpl extends ServiceImpl<PostVectorMetaMapper, PostVectorMetaEntity> implements PostVectorMetaDao {

    @Override
    public PostVectorMetaEntity getByPostId(Long postId) {
        // 根据帖子ID查询向量元数据
        return lambdaQuery()
                .eq(PostVectorMetaEntity::getPostId, postId)
                .one();
    }

    @Override
    public List<PostVectorMetaEntity> listByPostIds(List<Long> postIds) {
        // 批量查询向量元数据
        return lambdaQuery()
                .in(PostVectorMetaEntity::getPostId, postIds)
                .list();
    }

    @Override
    public boolean saveOrUpdateMeta(Long postId, String vectorKey, String tagsHash) {
        // 查询是否存在
        PostVectorMetaEntity existing = getByPostId(postId);
        
        if (existing != null) {
            // 更新元数据并递增版本号
            existing.incrementVersion();
            existing.setVectorKey(vectorKey);
            existing.setTagsHash(tagsHash);
            return updateById(existing);
        } else {
            // 创建新元数据
            PostVectorMetaEntity meta = PostVectorMetaEntity.of(postId);
            meta.setVectorKey(vectorKey);
            meta.setTagsHash(tagsHash);
            return save(meta);
        }
    }

    @Override
    public boolean incrementVersion(Long postId) {
        // 更新向量版本号
        return lambdaUpdate()
                .eq(PostVectorMetaEntity::getPostId, postId)
                .setSql("vector_version = vector_version + 1")
                .update();
    }

    @Override
    public boolean needUpdate(Long postId, String currentTagsHash) {
        // 判断向量是否需要更新
        PostVectorMetaEntity meta = getByPostId(postId);
        
        if (meta == null) {
            // 不存在，需要创建
            return true;
        }
        
        // 标签hash不一致，需要更新
        return !currentTagsHash.equals(meta.getTagsHash());
    }
}
