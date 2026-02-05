package com.szu.alumni.application.community.embedding;

import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.util.VectorUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 标签向量服务
 * 管理标签到向量的映射，提供标签向量查询功能
 * 使用简化方案：基于标签hash生成固定向量
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TagVectorService {

    @Qualifier("customRedisTemplate")
    private final RedisTemplate<String, Object> redisTemplate;

    // Redis key前缀
    private static final String TAG_VECTOR_PREFIX = "tag:vector:";
    
    // 标签向量维度
    private static final int TAG_VECTOR_DIM = 200;

    // 常用标签列表（用于初始化）
    private static final List<String> COMMON_TAGS = Arrays.asList(
        "校园生活", "学习分享", "运动健身", "美食", "旅游",
        "篮球", "足球", "羽毛球", "跑步", "游泳",
        "编程", "设计", "摄影", "音乐", "电影",
        "求职", "实习", "考研", "考公", "留学",
        "闲置", "二手", "求购", "出租", "寻物",
        "活动", "讲座", "招募", "志愿", "比赛",
        "图书馆", "食堂", "宿舍", "教室", "操场",
        "社团", "学生会", "班级", "专业", "课程"
    );

    /**
     * 应用启动时初始化常用标签向量
     */
    @PostConstruct
    public void initCommonTagVectors() {
        try {
            log.info("开始初始化常用标签向量，共{}个标签", COMMON_TAGS.size());
            int count = 0;
            
            for (String tag : COMMON_TAGS) {
                // 检查是否已存在
                String key = TAG_VECTOR_PREFIX + tag;
                if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                    // 生成并存储向量
                    float[] vector = generateTagVector(tag);
                    redisTemplate.opsForValue().set(key, vector);
                    count++;
                }
            }
            
            log.info("标签向量初始化完成，新增{}个标签", count);
        } catch (Exception e) {
            log.error("标签向量初始化失败", e);
        }
    }

    /**
     * 获取标签向量
     * 如果标签不存在，则生成新向量并缓存
     * 
     * @param tag 标签名称
     * @return 标签向量（200维）
     */
    public float[] getTagVector(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return VectorUtil.zeros(TAG_VECTOR_DIM);
        }

        String key = TAG_VECTOR_PREFIX + tag;
        
        // 先从缓存获取
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof float[]) {
            return (float[]) cached;
        }

        // 缓存未命中，生成新向量
        float[] vector = generateTagVector(tag);
        
        // 存储到缓存（永久有效）
        redisTemplate.opsForValue().set(key, vector);
        
        return vector;
    }

    /**
     * 批量获取标签向量
     * 
     * @param tags 标签列表
     * @return 标签向量列表
     */
    public List<float[]> getTagVectors(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }

        List<float[]> vectors = new ArrayList<>(tags.size());
        for (String tag : tags) {
            vectors.add(getTagVector(tag));
        }
        return vectors;
    }

    /**
     * 生成标签向量（简化方案）
     * 基于标签字符串的hash值生成固定的向量
     * 
     * @param tag 标签名称
     * @return 标签向量（200维，已归一化）
     */
    private float[] generateTagVector(String tag) {
        // 使用标签的hashCode作为随机种子，确保相同标签生成相同向量
        Random random = new Random(tag.hashCode());
        
        float[] vector = new float[TAG_VECTOR_DIM];
        for (int i = 0; i < TAG_VECTOR_DIM; i++) {
            // 生成[-1, 1]范围的随机数
            vector[i] = (float) (random.nextGaussian());
        }
        
        // L2归一化
        return VectorUtil.normalize(vector);
    }

    /**
     * 计算多个标签的平均向量
     * 用于将帖子的多个标签合并为一个标签向量
     * 
     * @param tags 标签列表
     * @return 平均向量（200维）
     */
    public float[] getAverageTagVector(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return VectorUtil.zeros(TAG_VECTOR_DIM);
        }

        // 获取所有标签向量
        List<float[]> vectors = getTagVectors(tags);
        
        // 计算平均值
        float[] avgVector = new float[TAG_VECTOR_DIM];
        for (float[] vector : vectors) {
            for (int i = 0; i < TAG_VECTOR_DIM; i++) {
                avgVector[i] += vector[i];
            }
        }
        
        // 除以标签数量
        for (int i = 0; i < TAG_VECTOR_DIM; i++) {
            avgVector[i] /= vectors.size();
        }
        
        // 归一化
        return VectorUtil.normalize(avgVector);
    }

    /**
     * 预热标签向量缓存
     * 批量加载常用标签向量到缓存
     */
    public void warmupCache() {
        log.info("开始预热标签向量缓存");
        for (String tag : COMMON_TAGS) {
            getTagVector(tag);
        }
        log.info("标签向量缓存预热完成");
    }

    /**
     * 清除标签向量缓存
     * 
     * @param tag 标签名称
     */
    public void clearTagVector(String tag) {
        String key = TAG_VECTOR_PREFIX + tag;
        redisTemplate.delete(key);
        log.info("清除标签向量缓存: {}", tag);
    }

    /**
     * 获取标签向量维度
     */
    public static int getTagVectorDim() {
        return TAG_VECTOR_DIM;
    }
}
