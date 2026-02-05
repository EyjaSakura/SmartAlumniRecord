package com.szu.alumni.application.community.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * RedisStack向量索引配置
 * 在应用启动时创建向量索引（如果不存在）
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class RedisVectorConfig {

    @Qualifier("customRedisTemplate")
    private final RedisTemplate<String, Object> redisTemplate;

    // 向量索引名称
    private static final String POST_VECTOR_INDEX = "idx:post:vector";
    private static final String USER_VECTOR_INDEX = "idx:user:vector";

    // 向量配置参数
    private static final int VECTOR_DIM = 512;  // 向量维度
    private static final String DISTANCE_METRIC = "COSINE";  // 距离度量（余弦距离）
    private static final int M = 32;  // HNSW算法参数：每层最大邻居数（16-48）
    private static final int EF_CONSTRUCTION = 150;  // 构建索引时的候选列表大小
    private static final int EF_RUNTIME = 50;  // 查询时的候选列表大小

    /**
     * 应用启动时初始化向量索引
     */
    @PostConstruct
    public void initVectorIndex() {
        try {
            // 创建帖子向量索引
            createPostVectorIndex();
            
            // 创建用户向量索引
            createUserVectorIndex();
            
            log.info("RedisStack向量索引初始化成功");
        } catch (Exception e) {
            log.error("RedisStack向量索引初始化失败", e);
            // 不抛出异常，避免影响应用启动
        }
    }

    /**
     * 创建帖子向量索引
     * 索引结构：
     *   - vector: 512维向量，使用HNSW算法，余弦距离
     *   - post_id: 帖子ID（数值类型）
     *   - user_id: 用户ID（数值类型）
     *   - create_time: 创建时间戳（数值类型）
     *   - hot_score: 热度分（数值类型，用于过滤）
     */
    private void createPostVectorIndex() {
        redisTemplate.execute((RedisCallback<Object>) connection -> {
            try {
                // 先尝试删除旧索引（如果存在）
                try {
                    connection.execute("FT.DROPINDEX", POST_VECTOR_INDEX.getBytes());
                    log.info("删除旧的帖子向量索引: {}", POST_VECTOR_INDEX);
                } catch (Exception e) {
                    // 索引不存在，忽略异常
                }

                // 创建新索引
                connection.execute("FT.CREATE", 
                    POST_VECTOR_INDEX.getBytes(),
                    "ON".getBytes(), "HASH".getBytes(),
                    "PREFIX".getBytes(), "1".getBytes(), "post:vector:".getBytes(),
                    "SCHEMA".getBytes(),
                        // 向量字段
                        "vector".getBytes(), "VECTOR".getBytes(), "HNSW".getBytes(), "8".getBytes(),
                            "TYPE".getBytes(), "FLOAT32".getBytes(),
                            "DIM".getBytes(), String.valueOf(VECTOR_DIM).getBytes(),
                            "DISTANCE_METRIC".getBytes(), DISTANCE_METRIC.getBytes(),
                            "M".getBytes(), String.valueOf(M).getBytes(),
                            "EF_CONSTRUCTION".getBytes(), String.valueOf(EF_CONSTRUCTION).getBytes(),
                        // 帖子ID字段
                        "post_id".getBytes(), "NUMERIC".getBytes(),
                        // 用户ID字段
                        "user_id".getBytes(), "NUMERIC".getBytes(),
                        // 创建时间字段（时间戳）
                        "create_time".getBytes(), "NUMERIC".getBytes(),
                        // 热度分字段
                        "hot_score".getBytes(), "NUMERIC".getBytes()
                );

                log.info("成功创建帖子向量索引: {}, 维度: {}, 距离度量: {}", 
                    POST_VECTOR_INDEX, VECTOR_DIM, DISTANCE_METRIC);
                return null;
            } catch (Exception e) {
                log.error("创建帖子向量索引失败", e);
                throw e;
            }
        });
    }

    /**
     * 创建用户向量索引
     * 索引结构：
     *   - vector: 512维向量，使用HNSW算法，余弦距离
     *   - user_id: 用户ID（数值类型）
     *   - update_time: 更新时间戳（数值类型）
     *   - active_days: 活跃天数（数值类型，用于过滤）
     */
    private void createUserVectorIndex() {
        redisTemplate.execute((RedisCallback<Object>) connection -> {
            try {
                // 先尝试删除旧索引（如果存在）
                try {
                    connection.execute("FT.DROPINDEX", USER_VECTOR_INDEX.getBytes());
                    log.info("删除旧的用户向量索引: {}", USER_VECTOR_INDEX);
                } catch (Exception e) {
                    // 索引不存在，忽略异常
                }

                // 创建新索引
                connection.execute("FT.CREATE", 
                    USER_VECTOR_INDEX.getBytes(),
                    "ON".getBytes(), "HASH".getBytes(),
                    "PREFIX".getBytes(), "1".getBytes(), "user:vector:".getBytes(),
                    "SCHEMA".getBytes(),
                        // 向量字段
                        "vector".getBytes(), "VECTOR".getBytes(), "HNSW".getBytes(), "8".getBytes(),
                            "TYPE".getBytes(), "FLOAT32".getBytes(),
                            "DIM".getBytes(), String.valueOf(VECTOR_DIM).getBytes(),
                            "DISTANCE_METRIC".getBytes(), DISTANCE_METRIC.getBytes(),
                            "M".getBytes(), String.valueOf(M).getBytes(),
                            "EF_CONSTRUCTION".getBytes(), String.valueOf(EF_CONSTRUCTION).getBytes(),
                        // 用户ID字段
                        "user_id".getBytes(), "NUMERIC".getBytes(),
                        // 更新时间字段（时间戳）
                        "update_time".getBytes(), "NUMERIC".getBytes(),
                        // 活跃天数字段
                        "active_days".getBytes(), "NUMERIC".getBytes()
                );

                log.info("成功创建用户向量索引: {}, 维度: {}, 距离度量: {}", 
                    USER_VECTOR_INDEX, VECTOR_DIM, DISTANCE_METRIC);
                return null;
            } catch (Exception e) {
                log.error("创建用户向量索引失败", e);
                throw e;
            }
        });
    }

    /**
     * 获取向量维度
     */
    public static int getVectorDim() {
        return VECTOR_DIM;
    }

    /**
     * 获取帖子向量索引名称
     */
    public static String getPostVectorIndex() {
        return POST_VECTOR_INDEX;
    }

    /**
     * 获取用户向量索引名称
     */
    public static String getUserVectorIndex() {
        return USER_VECTOR_INDEX;
    }

    /**
     * 获取查询时的EF参数
     */
    public static int getEfRuntime() {
        return EF_RUNTIME;
    }
}
