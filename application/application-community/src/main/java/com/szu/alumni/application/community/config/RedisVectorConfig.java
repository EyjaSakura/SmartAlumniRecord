package com.szu.alumni.application.community.config;

import com.szu.alumni.component.cache.constant.CacheConstants;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RSearch;
import org.redisson.api.RedissonClient;
import org.redisson.api.search.index.FieldIndex;
import org.redisson.api.search.index.IndexOptions;
import org.redisson.api.search.index.IndexType;
import org.redisson.api.search.index.VectorDistParam;
import org.redisson.api.search.index.VectorTypeParam;
import org.springframework.context.annotation.Configuration;

/**
 * RedisStack向量索引配置
 * 使用Redisson原生RSearch API创建帖子/用户向量索引
 * 原因：项目使用Redisson作为Redis驱动，RedissonConnection不支持connection.execute()原生命令，
 *       必须通过Redisson自身的RSearch API执行FT.CREATE/FT.DROPINDEX命令。
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class RedisVectorConfig {

    // 使用RedissonClient.getSearch()执行FT.CREATE/FT.DROPINDEX，
    // 避免RedissonConnection.execute()抛出UnsupportedOperationException
    private final RedissonClient redissonClient;

    // 向量索引名称
    private static final String POST_VECTOR_INDEX = "idx:post:vector";
    private static final String USER_VECTOR_INDEX = "idx:user:vector";

    // 向量配置参数
    // 与 application-agent 的 DashScope text-embedding-v3 默认输出维度保持一致（1024维）
    // 若 agent 中配置了 spring.ai.dashscope.embedding.options.dimensions，需同步修改此值
    private static final int    VECTOR_DIM      = 1024;      // 向量维度（1024维，与text-embedding-v3对齐）
    private static final int    M               = 32;        // HNSW每层最大邻居数（16-48，越大召回越准但内存越大）
    private static final int    EF_CONSTRUCTION = 150;       // 构建索引时的候选列表大小（影响索引质量）
    private static final int    EF_RUNTIME      = 50;        // 查询时的候选列表大小（影响查询精度）

    /**
     * 应用启动时初始化向量索引
     * 捕获所有异常，避免索引创建失败影响应用正常启动
     */
    @PostConstruct
    public void initVectorIndex() {
        try {
            // 获取Redisson RSearch实例（用于执行FT.CREATE/FT.DROPINDEX命令）
            RSearch search = redissonClient.getSearch();

            createPostVectorIndex(search);
            createUserVectorIndex(search);

            log.info("RedisStack向量索引初始化成功");
        } catch (Exception e) {
            // 索引初始化失败不中断启动，运行期向量召回降级为空列表
            log.error("RedisStack向量索引初始化失败，向量召回功能将不可用", e);
        }
    }

    /**
     * 创建帖子向量索引
     * 索引字段：
     *   - vector     : 512维FLOAT32，HNSW算法，余弦距离（用于KNN向量检索）
     *   - post_id    : NUMERIC（用于结果中提取帖子ID）
     *   - user_id    : NUMERIC
     *   - create_time: NUMERIC（时效性过滤）
     *   - hot_score  : NUMERIC（热度过滤）
     */
    private void createPostVectorIndex(RSearch search) {
        // 先删除旧索引（保证幂等），索引不存在时忽略异常
        try {
            search.dropIndex(POST_VECTOR_INDEX);
            log.info("删除旧的帖子向量索引: {}", POST_VECTOR_INDEX);
        } catch (Exception ignored) {}

        // 使用Redisson RSearch API创建帖子向量索引
        // 索引前缀与CacheConstants.POST_VECTOR_PREFIX保持一致，确保VectorStoreService存储的key被索引到
        search.createIndex(
                POST_VECTOR_INDEX,
                IndexOptions.defaults()
                        .on(IndexType.HASH)
                        .prefix(CacheConstants.POST_VECTOR_PREFIX),
                // 512维HNSW向量字段（余弦距离，主要召回字段）
                FieldIndex.hnswVector("vector")
                        .type(VectorTypeParam.Type.FLOAT32)
                        .dim(VECTOR_DIM)
                        .distance(VectorDistParam.DistanceMetric.COSINE)
                        .m(M)
                        .efConstruction(EF_CONSTRUCTION)
                        .efRuntime(EF_RUNTIME),
                // 辅助数值字段（用于结果解析和过滤）
                FieldIndex.numeric("post_id"),
                FieldIndex.numeric("user_id"),
                FieldIndex.numeric("create_time"),
                FieldIndex.numeric("hot_score")
        );

        log.info("成功创建帖子向量索引: {}, 维度: {}, M: {}, EF_CONSTRUCTION: {}",
                POST_VECTOR_INDEX, VECTOR_DIM, M, EF_CONSTRUCTION);
    }

    /**
     * 创建用户向量索引
     * 索引字段：
     *   - vector     : 512维FLOAT32，HNSW算法，余弦距离（用于用户相似度计算）
     *   - user_id    : NUMERIC
     *   - update_time: NUMERIC（索引更新时间）
     *   - active_days: NUMERIC（活跃天数，用于筛选活跃用户）
     */
    private void createUserVectorIndex(RSearch search) {
        // 先删除旧索引（保证幂等），索引不存在时忽略异常
        try {
            search.dropIndex(USER_VECTOR_INDEX);
            log.info("删除旧的用户向量索引: {}", USER_VECTOR_INDEX);
        } catch (Exception ignored) {}

        // 使用Redisson RSearch API创建用户向量索引
        // 索引前缀与CacheConstants.USER_VECTOR_PREFIX保持一致
        search.createIndex(
                USER_VECTOR_INDEX,
                IndexOptions.defaults()
                        .on(IndexType.HASH)
                        .prefix(CacheConstants.USER_VECTOR_PREFIX),
                // 512维HNSW向量字段
                FieldIndex.hnswVector("vector")
                        .type(VectorTypeParam.Type.FLOAT32)
                        .dim(VECTOR_DIM)
                        .distance(VectorDistParam.DistanceMetric.COSINE)
                        .m(M)
                        .efConstruction(EF_CONSTRUCTION)
                        .efRuntime(EF_RUNTIME),
                // 辅助数值字段
                FieldIndex.numeric("user_id"),
                FieldIndex.numeric("update_time"),
                FieldIndex.numeric("active_days")
        );

        log.info("成功创建用户向量索引: {}, 维度: {}, M: {}, EF_CONSTRUCTION: {}",
                USER_VECTOR_INDEX, VECTOR_DIM, M, EF_CONSTRUCTION);
    }

    // ============================= 静态 getter（供其他 Service 读取配置）=============================

    /** 获取向量维度 */
    public static int getVectorDim() {
        return VECTOR_DIM;
    }

    /** 获取帖子向量索引名称 */
    public static String getPostVectorIndex() {
        return POST_VECTOR_INDEX;
    }

    /** 获取用户向量索引名称 */
    public static String getUserVectorIndex() {
        return USER_VECTOR_INDEX;
    }

    /** 获取查询时的 EF 参数 */
    public static int getEfRuntime() {
        return EF_RUNTIME;
    }
}
