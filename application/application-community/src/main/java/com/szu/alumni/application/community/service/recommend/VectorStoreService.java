package com.szu.alumni.application.community.service.recommend;

import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.embedding.PostEmbeddingGenerator;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.repository.dao.recommend.PostVectorMetaDao;
import com.szu.alumni.component.common.entity.recommend.PostVectorMetaEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 向量存储服务
 * 封装RedisStack向量存储和检索操作
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    @Qualifier("customRedisTemplate")
    private final RedisTemplate<String, Object> redisTemplate;

    private final PostEmbeddingGenerator embeddingGenerator;
    
    private final PostVectorMetaDao postVectorMetaDao;

    // Key前缀
    private static final String POST_VECTOR_PREFIX = "post:vector:";
    private static final String USER_VECTOR_PREFIX = "user:vector:";

    /**
     * 存储帖子向量到RedisStack
     * 
     * @param postId 帖子ID
     * @param vector 向量（512维）
     * @param post 帖子实体（用于存储元数据）
     * @return 是否成功
     */
    public boolean storePostVector(Long postId, float[] vector, PostEntity post) {
        if (postId == null || vector == null || post == null) {
            log.warn("参数为空，无法存储向量");
            return false;
        }

        // 验证向量维度
        if (!VectorUtil.isValid(vector, RedisVectorConfig.getVectorDim())) {
            log.error("向量无效: postId={}, vectorDim={}", postId, vector.length);
            return false;
        }

        try {
            String key = POST_VECTOR_PREFIX + postId;
            
            // 序列化向量
            byte[] vectorBytes = VectorUtil.serializeVector(vector);
            
            // 准备元数据
            Map<String, byte[]> hash = new HashMap<>();
            hash.put("vector".getBytes(), vectorBytes);
            hash.put("post_id".getBytes(), String.valueOf(postId).getBytes());
            hash.put("user_id".getBytes(), String.valueOf(post.getUserId()).getBytes());
            
            // 创建时间转为时间戳
            long createTimeStamp = post.getCreateTime() != null 
                ? post.getCreateTime().toEpochSecond(ZoneOffset.UTC) 
                : System.currentTimeMillis() / 1000;
            hash.put("create_time".getBytes(), String.valueOf(createTimeStamp).getBytes());
            
            // 计算热度分（点赞数 + 评论数*2 + 分享数*3）
            double hotScore = (post.getLikeCount() != null ? post.getLikeCount() : 0)
                + (post.getCommentCount() != null ? post.getCommentCount() * 2 : 0)
                + (post.getShareCount() != null ? post.getShareCount() * 3 : 0);
            hash.put("hot_score".getBytes(), String.valueOf(hotScore).getBytes());

            // 执行Redis HSET命令
            Boolean success = redisTemplate.execute((RedisCallback<Boolean>) connection -> {
                connection.hMSet(key.getBytes(), hash);
                return true;
            });

            if (Boolean.TRUE.equals(success)) {
                // 同步更新MySQL元数据表
                updatePostVectorMeta(postId, key);
                log.debug("成功存储帖子向量: postId={}, vectorDim={}", postId, vector.length);
                return true;
            }

            return false;

        } catch (Exception e) {
            log.error("存储帖子向量失败: postId={}", postId, e);
            return false;
        }
    }

    /**
     * 获取帖子向量
     * 
     * @param postId 帖子ID
     * @return 向量（512维），如果不存在返回null
     */
    public float[] getPostVector(Long postId) {
        if (postId == null) {
            return null;
        }

        try {
            String key = POST_VECTOR_PREFIX + postId;
            
            // 从Redis获取向量
            byte[] vectorBytes = redisTemplate.execute((RedisCallback<byte[]>) connection -> {
                return connection.hGet(key.getBytes(), "vector".getBytes());
            });

            if (vectorBytes == null || vectorBytes.length == 0) {
                log.debug("帖子向量不存在: postId={}", postId);
                return null;
            }

            // 反序列化向量
            return VectorUtil.deserializeVector(vectorBytes);

        } catch (Exception e) {
            log.error("获取帖子向量失败: postId={}", postId, e);
            return null;
        }
    }

    /**
     * KNN向量检索
     * 查找与目标向量最相似的帖子
     * 
     * @param userVector 用户兴趣向量
     * @param topK 返回Top K个最相似的帖子
     * @return 帖子ID列表（按相似度降序）
     */
    public List<Long> searchSimilarPosts(float[] userVector, int topK) {
        if (userVector == null || topK <= 0) {
            return new ArrayList<>();
        }

        // 验证向量
        if (!VectorUtil.isValid(userVector, RedisVectorConfig.getVectorDim())) {
            log.error("用户向量无效: vectorDim={}", userVector.length);
            return new ArrayList<>();
        }

        try {
            // 序列化查询向量
            byte[] vectorBytes = VectorUtil.serializeVector(userVector);

            // 构建KNN查询
            // FT.SEARCH idx:post:vector "*=>[KNN {topK} @vector $vec AS score]" 
            //   PARAMS 2 vec {vectorBytes} 
            //   SORTBY score 
            //   RETURN 1 post_id
            //   DIALECT 2
            
            List<Long> postIds = redisTemplate.execute((RedisCallback<List<Long>>) connection -> {
                try {
                    // 执行向量搜索
                    Object result = connection.execute(
                        "FT.SEARCH",
                        RedisVectorConfig.getPostVectorIndex().getBytes(),
                        String.format("*=>[KNN %d @vector $vec AS score]", topK).getBytes(),
                        "PARAMS".getBytes(),
                        "2".getBytes(),
                        "vec".getBytes(),
                        vectorBytes,
                        "SORTBY".getBytes(),
                        "score".getBytes(),
                        "RETURN".getBytes(),
                        "1".getBytes(),
                        "post_id".getBytes(),
                        "DIALECT".getBytes(),
                        "2".getBytes()
                    );

                    // 解析搜索结果
                    return parseSearchResult(result);

                } catch (Exception e) {
                    log.error("执行向量搜索失败", e);
                    return new ArrayList<>();
                }
            });

            log.info("向量搜索完成: topK={}, resultCount={}", topK, postIds != null ? postIds.size() : 0);
            return postIds != null ? postIds : new ArrayList<>();

        } catch (Exception e) {
            log.error("向量搜索失败: topK={}", topK, e);
            return new ArrayList<>();
        }
    }

    /**
     * 更新用户向量
     * 
     * @param userId 用户ID
     * @param vector 用户兴趣向量
     * @return 是否成功
     */
    public boolean updateUserVector(Long userId, float[] vector) {
        if (userId == null || vector == null) {
            return false;
        }

        // 验证向量
        if (!VectorUtil.isValid(vector, RedisVectorConfig.getVectorDim())) {
            log.error("用户向量无效: userId={}, vectorDim={}", userId, vector.length);
            return false;
        }

        try {
            String key = USER_VECTOR_PREFIX + userId;
            
            // 序列化向量
            byte[] vectorBytes = VectorUtil.serializeVector(vector);
            
            // 准备元数据
            Map<String, byte[]> hash = new HashMap<>();
            hash.put("vector".getBytes(), vectorBytes);
            hash.put("user_id".getBytes(), String.valueOf(userId).getBytes());
            hash.put("update_time".getBytes(), String.valueOf(System.currentTimeMillis() / 1000).getBytes());
            hash.put("active_days".getBytes(), "0".getBytes()); // 活跃天数，后续可从用户画像获取

            // 执行Redis HSET命令
            Boolean success = redisTemplate.execute((RedisCallback<Boolean>) connection -> {
                connection.hMSet(key.getBytes(), hash);
                return true;
            });

            log.debug("更新用户向量: userId={}, success={}", userId, success);
            return Boolean.TRUE.equals(success);

        } catch (Exception e) {
            log.error("更新用户向量失败: userId={}", userId, e);
            return false;
        }
    }

    /**
     * 删除帖子向量
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    public boolean deletePostVector(Long postId) {
        if (postId == null) {
            return false;
        }

        try {
            String key = POST_VECTOR_PREFIX + postId;
            Boolean success = redisTemplate.delete(key);
            
            // 同步删除MySQL元数据
            postVectorMetaDao.removeById(postId);
            
            log.info("删除帖子向量: postId={}, success={}", postId, success);
            return Boolean.TRUE.equals(success);

        } catch (Exception e) {
            log.error("删除帖子向量失败: postId={}", postId, e);
            return false;
        }
    }

    /**
     * 批量存储帖子向量
     * 
     * @param posts 帖子列表
     * @return 成功数量
     */
    public int batchStorePostVectors(List<PostEntity> posts) {
        if (posts == null || posts.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        for (PostEntity post : posts) {
            try {
                // 生成向量
                float[] vector = embeddingGenerator.generatePostVector(post);
                
                // 存储向量
                if (storePostVector(post.getId(), vector, post)) {
                    successCount++;
                }
            } catch (Exception e) {
                log.error("批量存储帖子向量失败: postId={}", post.getId(), e);
            }
        }

        log.info("批量存储帖子向量完成: total={}, success={}", posts.size(), successCount);
        return successCount;
    }

    /**
     * 更新帖子向量元数据到MySQL
     * 
     * @param postId 帖子ID
     * @param vectorKey Redis中的向量key
     */
    private void updatePostVectorMeta(Long postId, String vectorKey) {
        try {
            PostVectorMetaEntity meta = postVectorMetaDao.getById(postId);
            if (meta == null) {
                // 新增
                meta = PostVectorMetaEntity.builder()
                    .postId(postId)
                    .vectorKey(vectorKey)
                    .vectorDim(RedisVectorConfig.getVectorDim())
                    .vectorVersion(1)
                    .build();
                postVectorMetaDao.save(meta);
            } else {
                // 更新版本号
                meta.setVectorVersion(meta.getVectorVersion() + 1);
                meta.setVectorKey(vectorKey);
                postVectorMetaDao.updateById(meta);
            }
        } catch (Exception e) {
            log.error("更新帖子向量元数据失败: postId={}", postId, e);
        }
    }

    /**
     * 解析Redis搜索结果
     * FT.SEARCH返回格式: [总数, key1, [field1, value1, ...], key2, [field2, value2, ...], ...]
     * 
     * @param result 搜索结果
     * @return 帖子ID列表
     */
    private List<Long> parseSearchResult(Object result) {
        List<Long> postIds = new ArrayList<>();
        
        if (!(result instanceof List)) {
            return postIds;
        }

        try {
            List<?> resultList = (List<?>) result;
            if (resultList.isEmpty()) {
                return postIds;
            }

            // 第一个元素是结果总数
            // 从第二个元素开始，每两个元素为一组：[key, [field, value, ...]]
            for (int i = 1; i < resultList.size(); i += 2) {
                if (i + 1 >= resultList.size()) {
                    break;
                }

                // 获取文档内容
                Object docData = resultList.get(i + 1);
                if (docData instanceof List) {
                    List<?> fields = (List<?>) docData;
                    // 查找post_id字段
                    for (int j = 0; j < fields.size(); j += 2) {
                        if (j + 1 >= fields.size()) {
                            break;
                        }
                        
                        String fieldName = new String((byte[]) fields.get(j));
                        if ("post_id".equals(fieldName)) {
                            String postIdStr = new String((byte[]) fields.get(j + 1));
                            postIds.add(Long.parseLong(postIdStr));
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("解析搜索结果失败", e);
        }

        return postIds;
    }

    /**
     * 检查帖子向量是否存在
     * 
     * @param postId 帖子ID
     * @return 是否存在
     */
    public boolean existsPostVector(Long postId) {
        if (postId == null) {
            return false;
        }
        String key = POST_VECTOR_PREFIX + postId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
