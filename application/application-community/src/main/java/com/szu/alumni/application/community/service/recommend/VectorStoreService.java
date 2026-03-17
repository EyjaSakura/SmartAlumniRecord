package com.szu.alumni.application.community.service.recommend;

import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.embedding.PostEmbeddingGenerator;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.repository.dao.recommend.PostVectorMetaDao;
import com.szu.alumni.component.common.entity.recommend.PostVectorMetaEntity;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RSearch;
import org.redisson.api.RedissonClient;
import org.redisson.api.search.query.QueryOptions;
import org.redisson.api.search.query.ReturnAttribute;
import org.redisson.api.search.query.SearchResult;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;
import java.util.List;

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

    private final PostEmbeddingGenerator embeddingGenerator;

    private final PostVectorMetaDao postVectorMetaDao;

    private final RedisClient redisClient;

    // 使用RedissonClient.getSearch()执行FT.SEARCH向量检索
    // 原因：Redisson的RedissonConnection.execute()不支持原生命令，必须通过RSearch API
    private final RedissonClient redissonClient;

    /**
     * 存储帖子向量到RedisStack
     * 
     * @param postId 帖子ID
     * @param vector 向量（512维）
     * @param post 帖子实体（用于存储元数据）
     * @return 是否成功
     */
    public boolean storePostVector(Long postId, float[] vector, PostEntity post) {
        // 使用AssertUtil校验必填参数
        AssertUtil.notNull(postId, "帖子ID不能为空");
        AssertUtil.notNull(vector, "向量不能为空");
        AssertUtil.notNull(post, "帖子实体不能为空");

        // 验证向量维度
        if (!VectorUtil.isValid(vector, RedisVectorConfig.getVectorDim())) {
            log.error("向量无效: postId={}, vectorDim={}", postId, vector.length);
            return false;
        }

        try {
            // 使用CacheConstants生成缓存键
            String key = CacheConstants.getPostVectorKey(postId);
            
            // 序列化向量
            byte[] vectorBytes = VectorUtil.serializeVector(vector);
            
            // 准备元数据（Map的key必须是byte[]类型）
            Map<byte[], byte[]> hash = new HashMap<>();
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

            // 调用RedisClient批量设置Hash（支持byte[]）
            Boolean success = redisClient.hmsetBytes(key, hash);

            if (Boolean.TRUE.equals(success)) {
                // 同步更新MySQL元数据表，保存内容指纹（标题+标签+正文摘要的hash）
                String fingerprint = computeContentFingerprint(post);
                updatePostVectorMeta(postId, key, fingerprint);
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
        // 使用AssertUtil校验参数
        AssertUtil.notNull(postId, "帖子ID不能为空");

        try {
            // 使用CacheConstants生成缓存键
            String key = CacheConstants.getPostVectorKey(postId);
            
            // 调用RedisClient从Redis获取向量（支持byte[]）
            byte[] vectorBytes = redisClient.hgetBytes(key, "vector");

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
     * 使用Redisson RSearch API执行 FT.SEARCH，查找与用户兴趣向量最相似的帖子
     * 注意：不能使用 redisClient.executeRaw() + connection.execute()，
     *       因为 RedissonConnection.execute() 不支持原生命令（抛出UnsupportedOperationException）
     *
     * @param userVector 用户兴趣向量（512维）
     * @param topK       返回Top K个最相似的帖子
     * @return 帖子ID列表（按相似度升序，余弦距离越小越相似）
     */
    public List<Long> searchSimilarPosts(float[] userVector, int topK) {
        AssertUtil.notNull(userVector, "用户向量不能为空");

        if (topK <= 0) {
            return new ArrayList<>();
        }

        if (!VectorUtil.isValid(userVector, RedisVectorConfig.getVectorDim())) {
            log.error("用户向量无效: vectorDim={}", userVector.length);
            return new ArrayList<>();
        }

        try {
            // 序列化查询向量为小端序FLOAT32字节数组（RedisStack要求）
            byte[] vectorBytes = VectorUtil.serializeVector(userVector);

            // 使用 StringCodec 初始化 RSearch，避免默认 Kryo5 编解码器解析 FT.SEARCH 返回值时
            // 遇到未注册类型抛出 KryoException: unregistered class ID
            RSearch search = redissonClient.getSearch(StringCodec.INSTANCE);
            SearchResult result = search.search(
                    RedisVectorConfig.getPostVectorIndex(),
                    // KNN查询语法：返回topK个最近邻，相似度分数别名为score
                    String.format("*=>[KNN %d @vector $vec AS score]", topK),
                    QueryOptions.defaults()
                            // 传入查询向量字节数组（$vec参数）
                            .params(Map.of("vec", vectorBytes))
                            // 按score升序排序（余弦距离，值越小越相似）
                            .sortBy("score")
                            // 只返回post_id字段，减少网络传输量
                            .returnAttributes(new ReturnAttribute("post_id"))
                            // 分页：从0开始取topK条
                            .limit(0, topK)
                            // dialect=2是向量搜索必须的参数
                            .dialect(2)
            );

            if (result == null || result.getDocuments() == null || result.getDocuments().isEmpty()) {
                log.debug("向量搜索无结果: topK={}", topK);
                return new ArrayList<>();
            }

            // 从Document的attributes中提取post_id字段值
            List<Long> postIds = result.getDocuments().stream()
                    .map(doc -> {
                        if (doc.getAttributes() == null) {
                            return null;
                        }
                        Object postIdObj = doc.getAttributes().get("post_id");
                        if (postIdObj == null) {
                            return null;
                        }
                        try {
                            return Long.parseLong(postIdObj.toString());
                        } catch (NumberFormatException e) {
                            log.warn("解析post_id失败: {}", postIdObj);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            log.info("向量搜索完成: topK={}, resultCount={}", topK, postIds.size());
            return postIds;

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
        // 使用AssertUtil校验必填参数
        AssertUtil.notNull(userId, "用户ID不能为空");
        AssertUtil.notNull(vector, "向量不能为空");

        // 验证向量
        if (!VectorUtil.isValid(vector, RedisVectorConfig.getVectorDim())) {
            log.error("用户向量无效: userId={}, vectorDim={}", userId, vector.length);
            return false;
        }

        try {
            // 使用CacheConstants生成缓存键
            String key = CacheConstants.getUserVectorKey(userId);
            
            // 序列化向量
            byte[] vectorBytes = VectorUtil.serializeVector(vector);
            
            // 准备元数据（Map的key必须是byte[]类型）
            Map<byte[], byte[]> hash = new HashMap<>();
            hash.put("vector".getBytes(), vectorBytes);
            hash.put("user_id".getBytes(), String.valueOf(userId).getBytes());
            hash.put("update_time".getBytes(), String.valueOf(System.currentTimeMillis() / 1000).getBytes());
            hash.put("active_days".getBytes(), "0".getBytes()); // 活跃天数，后续可从用户画像获取

            // 执行Redis HSET命令
            Boolean success = redisClient.hmsetBytes(key, hash);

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
            // 使用CacheConstants生成缓存键
            String key = CacheConstants.getPostVectorKey(postId);
            
            // 调用RedisClient删除缓存
            redisClient.delete(key);
            
            // 同步删除MySQL元数据
            postVectorMetaDao.removeById(postId);
            
            log.info("删除帖子向量: postId={}", postId);
            return true;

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
                // 调用PostEmbeddingGenerator生成向量
                float[] vector = embeddingGenerator.generatePostVector(post);
                
                // 调用storePostVector存储向量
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
     * 判断帖子是否需要（重新）向量化
     * 判断依据：
     *   - tb_post_vector_meta 中无记录 → 从未向量化，需要
     *   - 内容指纹变化 → 标题/标签/正文有修改，需要重新向量化
     *   - 内容指纹相同 → 已向量化且内容未变，跳过
     *
     * @param post 帖子实体
     * @return true=需要向量化，false=可跳过
     */
    public boolean needsVectorUpdate(PostEntity post) {
        try {
            // 计算当前内容指纹（覆盖所有参与向量化的字段）
            String currentFingerprint = computeContentFingerprint(post);
            return postVectorMetaDao.needUpdate(post.getId(), currentFingerprint);
        } catch (Exception e) {
            log.error("检查向量是否需要更新失败: postId={}", post.getId(), e);
            // 检查失败时保守地认为需要更新
            return true;
        }
    }

    /**
     * 更新帖子向量元数据到MySQL（含内容指纹）
     * 使用 DAO 的 saveOrUpdateMeta 方法，保证内容指纹正确持久化
     *
     * @param postId      帖子ID
     * @param vectorKey   Redis中的向量key
     * @param fingerprint 当前内容指纹（用于后续判断是否需要重新向量化）
     */
    private void updatePostVectorMeta(Long postId, String vectorKey, String fingerprint) {
        try {
            // 使用DAO的saveOrUpdateMeta统一处理新增/更新逻辑，同时持久化内容指纹
            postVectorMetaDao.saveOrUpdateMeta(postId, vectorKey, fingerprint);
        } catch (Exception e) {
            log.error("更新帖子向量元数据失败: postId={}", postId, e);
        }
    }

    /**
     * 计算帖子内容指纹（存储在 tags_hash 列）
     * 覆盖所有参与向量化的字段：标题 + 标签 + 正文摘要
     * 任意字段变化都会导致指纹变化，从而触发重新向量化
     *
     * 格式："{标题}|{排序后标签,拼接}|{正文前200字}"
     *
     * @param post 帖子实体
     * @return 哈希字符串
     */
    private String computeContentFingerprint(PostEntity post) {
        StringBuilder sb = new StringBuilder();

        // 1. 标题（权重最高，变化最频繁）
        if (post.getTitle() != null && !post.getTitle().isBlank()) {
            sb.append(post.getTitle().trim());
        }

        // 2. 标签（排序后拼接，保证顺序无关性）
        if (post.getTags() != null && !post.getTags().isEmpty()) {
            sb.append("|");
            sb.append(post.getTags().stream().sorted().collect(Collectors.joining(",")));
        }

        // 3. 正文摘要（前200字，与 buildPostText 的截取范围一致）
        if (post.getContent() != null && !post.getContent().isBlank()) {
            sb.append("|");
            String content = post.getContent().trim();
            sb.append(content.length() > 200 ? content.substring(0, 200) : content);
        }

        return String.valueOf(sb.toString().hashCode());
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
        // 使用CacheConstants生成缓存键
        String key = CacheConstants.getPostVectorKey(postId);
        // 调用RedisClient检查键是否存在
        return Boolean.TRUE.equals(redisClient.hasKey(key));
    }
}
