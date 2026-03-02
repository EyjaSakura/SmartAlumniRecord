package com.szu.alumni.application.community.embedding;

import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.feign.client.agent.EmbeddingClient;
import com.szu.alumni.framework.base.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 帖子向量生成器
 * 将帖子内容转换为512维向量，用于推荐系统的语义相似度计算
 *
 * 生成策略（优先级从高到低）：
 *   1. 主方案：调用 application-agent 的 DashScope Embedding API，
 *              以"标题 + 标签 + 内容摘要"为文本输入，生成语义向量后缩放到512维
 *   2. 降级方案：若 agent 服务不可用或调用失败，
 *              回退到基于标签哈希的本地向量生成方案（无需外部依赖）
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostEmbeddingGenerator {

    // 通过 Feign 调用 application-agent 的 Embedding 接口（DashScope 文本向量）
    private final EmbeddingClient embeddingClient;
    // 降级方案使用的标签向量服务
    private final TagVectorService tagVectorService;

    // 输入给 Embedding 模型的内容摘要最大长度（避免超出 token 限制）
    private static final int CONTENT_PREVIEW_MAX_LEN = 500;

    /**
     * 为帖子生成512维特征向量
     * 优先使用 DashScope 语义向量，失败则降级为标签哈希向量
     *
     * @param post 帖子实体
     * @return 512维归一化向量
     */
    public float[] generatePostVector(PostEntity post) {
        if (post == null) {
            log.warn("帖子为空，返回零向量");
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }

        // 1. 尝试调用 agent 获取语义向量（主方案）
        float[] semanticVector = getSemanticVector(post);
        if (semanticVector != null) {
            log.debug("帖子语义向量生成成功（DashScope）: postId={}", post.getId());
            return semanticVector;
        }

        // 2. 降级：使用本地标签哈希向量
        log.warn("DashScope 向量获取失败，降级到标签哈希方案: postId={}", post.getId());
        return generateFallbackVector(post);
    }

    /**
     * 调用 DashScope Embedding API 生成语义向量
     * 输入文本 = 标题 + 标签 + 内容摘要，覆盖帖子的核心语义信息
     *
     * @param post 帖子实体
     * @return 归一化后的512维向量，失败返回 null
     */
    private float[] getSemanticVector(PostEntity post) {
        try {
            // 拼接帖子文本：标题（权重最高）+ 标签 + 内容摘要
            String text = buildPostText(post);
            if (text.isBlank()) {
                log.debug("帖子文本内容为空，跳过语义向量: postId={}", post.getId());
                return null;
            }

            // 调用 EmbeddingClient（Feign → application-agent → DashScope API）
            Result<EmbeddingResponse> result = embeddingClient.embedding(text);

            if (!result.isSuccess() || result.getData() == null) {
                log.warn("EmbeddingClient 返回失败: postId={}, msg={}", post.getId(), result.getMessage());
                return null;
            }

            EmbeddingResponse response = result.getData();
            if (response.getResults() == null || response.getResults().isEmpty()) {
                log.warn("EmbeddingResponse 结果为空: postId={}", post.getId());
                return null;
            }

            // 提取原始向量（DashScope text-embedding-v3 默认1024维）
            float[] rawVector = response.getResults().get(0).getOutput();
            if (rawVector == null || rawVector.length == 0) {
                return null;
            }

            // 将原始向量缩放到系统目标维度（512维），使用平均池化保留最多信息
            return resizeVector(rawVector, RedisVectorConfig.getVectorDim());

        } catch (Exception e) {
            // Feign 调用失败（agent 服务宕机、网络超时等）时静默降级，不影响推荐主流程
            log.warn("调用 EmbeddingClient 失败，将降级处理: postId={}, error={}", post.getId(), e.getMessage());
            return null;
        }
    }

    /**
     * 构建帖子的输入文本
     * 格式："{标题} {标签1} {标签2} {内容摘要}"
     * 标题重复两次以提高其在向量中的权重
     *
     * @param post 帖子实体
     * @return 组合文本，用于 Embedding
     */
    private String buildPostText(PostEntity post) {
        StringBuilder sb = new StringBuilder();

        // 标题（最重要，重复一次增强权重）
        if (post.getTitle() != null && !post.getTitle().isBlank()) {
            sb.append(post.getTitle()).append(" ").append(post.getTitle()).append(" ");
        }

        // 标签（直接拼接，语义信号强）
        List<String> tags = post.getTags();
        if (tags != null && !tags.isEmpty()) {
            sb.append(String.join(" ", tags)).append(" ");
        }

        // 内容摘要（取前500字，避免超出token限制）
        if (post.getContent() != null && !post.getContent().isBlank()) {
            String content = post.getContent().trim();
            if (content.length() > CONTENT_PREVIEW_MAX_LEN) {
                content = content.substring(0, CONTENT_PREVIEW_MAX_LEN);
            }
            sb.append(content);
        }

        return sb.toString().trim();
    }

    /**
     * 将任意维度的向量缩放到目标维度（平均池化）
     * 原维度 > 目标维度：将相邻多个值取平均（保留信息最多）
     * 原维度 < 目标维度：补零填充
     * 原维度 = 目标维度：直接归一化返回
     *
     * @param raw       原始向量（任意维度）
     * @param targetDim 目标维度（512）
     * @return 目标维度的归一化向量
     */
    private float[] resizeVector(float[] raw, int targetDim) {
        if (raw.length == targetDim) {
            return VectorUtil.normalize(raw);
        }

        float[] result = new float[targetDim];

        if (raw.length < targetDim) {
            // 原维度不足：直接复制，剩余补零
            System.arraycopy(raw, 0, result, 0, raw.length);
            return VectorUtil.normalize(result);
        }

        // 原维度过大：平均池化（将 raw.length 个值均匀映射到 targetDim 个桶）
        // 例如 1024→512：每两个值取平均
        int srcIdx = 0;
        int groupSize = raw.length / targetDim;
        int remainder  = raw.length % targetDim;
        for (int i = 0; i < targetDim; i++) {
            // 前 remainder 个桶多分一个元素
            int count = groupSize + (i < remainder ? 1 : 0);
            float sum = 0f;
            for (int j = 0; j < count; j++) {
                sum += raw[srcIdx++];
            }
            result[i] = sum / count;
        }

        return VectorUtil.normalize(result);
    }

    /**
     * 降级方案：基于标签哈希的本地向量生成
     * 当 DashScope API 不可用时使用，无需外部依赖
     * 局限：同义词之间无语义相似性，只能做到"同标签推同标签"
     *
     * @param post 帖子实体
     * @return 512维归一化向量
     */
    private float[] generateFallbackVector(PostEntity post) {
        try {
            List<String> tags = post.getTags();
            if (tags == null || tags.isEmpty()) {
                log.debug("帖子无标签，返回零向量（降级）: postId={}", post.getId());
                return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
            }

            // 标签哈希向量：每个标签用 hashCode 作随机种子生成固定伪随机向量，取平均
            float[] tagVector = tagVectorService.getAverageTagVector(tags);

            // 填充到512维（标签向量200维，剩余补零）
            float[] fullVector = new float[RedisVectorConfig.getVectorDim()];
            System.arraycopy(tagVector, 0, fullVector, 0,
                    Math.min(tagVector.length, fullVector.length));

            return VectorUtil.normalize(fullVector);

        } catch (Exception e) {
            log.error("降级向量生成失败: postId={}", post.getId(), e);
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }
    }

    /**
     * 验证生成的向量是否有效
     *
     * @param vector 向量
     * @return 是否有效（维度正确且无 NaN/Inf）
     */
    public boolean validateVector(float[] vector) {
        return VectorUtil.isValid(vector, RedisVectorConfig.getVectorDim());
    }
}
