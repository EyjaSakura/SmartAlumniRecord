package com.szu.alumni.application.community.embedding;

import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostTypeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 帖子向量生成器
 * 将帖子转换为512维向量，用于推荐系统
 * 
 * 向量组成（512维）：
 *   - 标签 embedding（200维）：基于标签向量字典
 *   - 帖子类型 embedding（50维）：NORMAL、CLASS、NOTICE
 *   - 地理位置 embedding（32维）：经纬度特征
 *   - 时间特征 embedding（30维）：小时、星期
 *   - 保留维度（200维）：后续可扩展文本 embedding
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostEmbeddingGenerator {

    private final TagVectorService tagVectorService;

    // 向量各部分的维度
    private static final int TAG_DIM = 200;          // 标签向量维度
    private static final int TYPE_DIM = 50;          // 帖子类型向量维度
    private static final int LOCATION_DIM = 32;      // 地理位置向量维度
    private static final int TIME_DIM = 30;          // 时间特征向量维度
    private static final int RESERVED_DIM = 200;     // 保留维度

    // 帖子类型向量映射（预定义）
    private static final Map<String, float[]> TYPE_VECTORS = new HashMap<>();

    static {
        // 初始化帖子类型向量
        // 使用one-hot编码的变体，每种类型有固定的特征向量
        TYPE_VECTORS.put(PostTypeEnum.NORMAL.getValue(), generateTypeVector(0));
        TYPE_VECTORS.put(PostTypeEnum.CLASS.getValue(), generateTypeVector(1));
        TYPE_VECTORS.put(PostTypeEnum.NOTICE.getValue(), generateTypeVector(2));
    }

    /**
     * 为帖子生成特征向量
     * 
     * @param post 帖子实体
     * @return 512维向量（已归一化）
     */
    public float[] generatePostVector(PostEntity post) {
        if (post == null) {
            log.warn("帖子为空，返回零向量");
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }

        try {
            // 1. 标签向量（200维）
            float[] tagVector = embedTags(post.getTags());

            // 2. 帖子类型向量（50维）
            float[] typeVector = embedPostType(post.getPostType());

            // 3. 地理位置向量（32维）
            float[] locationVector = embedLocation(post.getLongitude(), post.getLatitude());

            // 4. 时间特征向量（30维）
            float[] timeVector = embedTime(post.getCreateTime());

            // 5. 保留向量（200维）- 目前填充零向量，后续可扩展
            float[] reservedVector = VectorUtil.zeros(RESERVED_DIM);

            // 拼接所有向量
            float[] fullVector = VectorUtil.concatenate(
                tagVector, 
                typeVector, 
                locationVector, 
                timeVector, 
                reservedVector
            );

            // 验证向量维度
            if (fullVector.length != RedisVectorConfig.getVectorDim()) {
                log.error("向量维度不匹配: expected={}, actual={}", 
                    RedisVectorConfig.getVectorDim(), fullVector.length);
                return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
            }

            // 最终归一化
            return VectorUtil.normalize(fullVector);

        } catch (Exception e) {
            log.error("生成帖子向量失败: postId={}", post.getId(), e);
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }
    }

    /**
     * 标签向量化
     * 获取帖子所有标签的平均向量
     * 
     * @param tags 标签列表
     * @return 200维标签向量
     */
    private float[] embedTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return VectorUtil.zeros(TAG_DIM);
        }

        // 获取标签的平均向量
        return tagVectorService.getAverageTagVector(tags);
    }

    /**
     * 帖子类型向量化
     * 将帖子类型转换为固定的向量表示
     * 
     * @param postType 帖子类型
     * @return 50维类型向量
     */
    private float[] embedPostType(String postType) {
        if (postType == null || !TYPE_VECTORS.containsKey(postType)) {
            // 默认使用NORMAL类型
            postType = PostTypeEnum.NORMAL.getValue();
        }
        return TYPE_VECTORS.get(postType);
    }

    /**
     * 地理位置向量化
     * 将经纬度转换为向量表示
     * 使用sin/cos编码来保持地理位置的连续性
     * 
     * @param longitude 经度
     * @param latitude 纬度
     * @return 32维位置向量
     */
    private float[] embedLocation(BigDecimal longitude, BigDecimal latitude) {
        float[] vector = new float[LOCATION_DIM];

        if (longitude == null || latitude == null) {
            // 没有位置信息，返回零向量
            return vector;
        }

        try {
            // 归一化经纬度到[-1, 1]范围
            // 经度范围：[-180, 180]，纬度范围：[-90, 90]
            double normLng = longitude.doubleValue() / 180.0;
            double normLat = latitude.doubleValue() / 90.0;

            // 使用sin/cos编码（多个频率）
            // 这样可以保持地理位置的周期性和连续性
            int idx = 0;
            for (int freq = 1; freq <= 4; freq++) {
                double freqMultiplier = Math.PI * freq;
                vector[idx++] = (float) Math.sin(normLng * freqMultiplier);
                vector[idx++] = (float) Math.cos(normLng * freqMultiplier);
                vector[idx++] = (float) Math.sin(normLat * freqMultiplier);
                vector[idx++] = (float) Math.cos(normLat * freqMultiplier);
            }

            // 填充剩余维度（如果有）
            while (idx < LOCATION_DIM) {
                vector[idx++] = 0.0f;
            }

        } catch (Exception e) {
            log.error("地理位置向量化失败: lng={}, lat={}", longitude, latitude, e);
        }

        return vector;
    }

    /**
     * 时间特征向量化
     * 提取发帖时间的小时、星期等特征
     * 
     * @param createTime 创建时间
     * @return 30维时间向量
     */
    private float[] embedTime(LocalDateTime createTime) {
        float[] vector = new float[TIME_DIM];

        if (createTime == null) {
            return vector;
        }

        try {
            int idx = 0;

            // 1. 小时特征（使用sin/cos编码，保持周期性）
            int hour = createTime.getHour();
            double hourAngle = 2 * Math.PI * hour / 24.0;
            vector[idx++] = (float) Math.sin(hourAngle);
            vector[idx++] = (float) Math.cos(hourAngle);

            // 多个频率的小时编码
            for (int freq = 2; freq <= 3; freq++) {
                double freqAngle = freq * hourAngle;
                vector[idx++] = (float) Math.sin(freqAngle);
                vector[idx++] = (float) Math.cos(freqAngle);
            }

            // 2. 星期特征（使用sin/cos编码）
            int dayOfWeek = createTime.getDayOfWeek().getValue(); // 1-7
            double weekAngle = 2 * Math.PI * dayOfWeek / 7.0;
            vector[idx++] = (float) Math.sin(weekAngle);
            vector[idx++] = (float) Math.cos(weekAngle);

            // 3. 是否周末
            boolean isWeekend = (dayOfWeek >= 6); // 6=周六, 7=周日
            vector[idx++] = isWeekend ? 1.0f : 0.0f;

            // 4. 时段特征（早晨、上午、下午、晚上、深夜）
            float[] timePeriod = encodeTimePeriod(hour);
            for (float v : timePeriod) {
                vector[idx++] = v;
            }

            // 5. 是否工作时间（9-18点）
            boolean isWorkTime = (hour >= 9 && hour < 18);
            vector[idx++] = isWorkTime ? 1.0f : 0.0f;

            // 填充剩余维度
            while (idx < TIME_DIM) {
                vector[idx++] = 0.0f;
            }

        } catch (Exception e) {
            log.error("时间特征向量化失败: createTime={}", createTime, e);
        }

        return vector;
    }

    /**
     * 时段编码（one-hot变体）
     * 
     * @param hour 小时（0-23）
     * @return 5维时段向量
     */
    private float[] encodeTimePeriod(int hour) {
        float[] period = new float[5];
        
        if (hour >= 0 && hour < 6) {
            period[0] = 1.0f; // 深夜（0-6点）
        } else if (hour >= 6 && hour < 9) {
            period[1] = 1.0f; // 早晨（6-9点）
        } else if (hour >= 9 && hour < 12) {
            period[2] = 1.0f; // 上午（9-12点）
        } else if (hour >= 12 && hour < 18) {
            period[3] = 1.0f; // 下午（12-18点）
        } else {
            period[4] = 1.0f; // 晚上（18-24点）
        }
        
        return period;
    }

    /**
     * 生成帖子类型向量（预定义）
     * 
     * @param typeIndex 类型索引（0, 1, 2...）
     * @return 50维类型向量
     */
    private static float[] generateTypeVector(int typeIndex) {
        float[] vector = new float[TYPE_DIM];
        
        // 使用one-hot编码的变体
        // 在对应位置设置1，其他位置使用小的随机值
        for (int i = 0; i < TYPE_DIM; i++) {
            if (i == typeIndex) {
                vector[i] = 1.0f;
            } else if (i < typeIndex + 10 && i > typeIndex - 10) {
                // 相邻位置有较小的值，表示类型相似性
                vector[i] = 0.1f;
            } else {
                vector[i] = 0.0f;
            }
        }
        
        return VectorUtil.normalize(vector);
    }

    /**
     * 验证生成的向量
     * 
     * @param vector 向量
     * @return 是否有效
     */
    public boolean validateVector(float[] vector) {
        return VectorUtil.isValid(vector, RedisVectorConfig.getVectorDim());
    }
}
