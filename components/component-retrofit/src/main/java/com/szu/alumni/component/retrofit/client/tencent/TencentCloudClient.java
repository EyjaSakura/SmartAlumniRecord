package com.szu.alumni.component.retrofit.client.tencent;

import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.tms.v20200713.TmsClient;
import com.tencentcloudapi.tms.v20200713.models.TextModerationRequest;
import com.tencentcloudapi.tms.v20200713.models.TextModerationResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 腾讯云业务客户端
 * 
 * <p>功能说明：
 * <ul>
 *   <li>封装腾讯云API，提供统一的业务接口</li>
 *   <li>自动处理签名认证</li>
 *   <li>统一异常处理和响应校验</li>
 *   <li>提供简化版方法，方便快速调用</li>
 *   <li>支持配置热更新（@RefreshScope）</li>
 * </ul>
 * 
 * @author SZU Alumni Team
 */
@Slf4j
@Component
@RefreshScope
public class TencentCloudClient {
    
    @Resource
    private TencentCloudHttpClient tencentCloudHttpClient;
    
    /**
     * 腾讯云 SecretId
     */
    @Value("${tencent.cloud.secret-id}")
    private String secretId;
    
    /**
     * 腾讯云 SecretKey
     */
    @Value("${tencent.cloud.secret-key}")
    private String secretKey;
    
    /**
     * 腾讯云地域
     */
    @Value("${tencent.cloud.region:ap-guangzhou}")
    private String region;
    
    /**
     * 业务类型
     */
    @Value("${tencent.cloud.tms.biz-type:TencentCloudDefault}")
    private String bizType;







    /**
     * 测试腾讯云文本内容安全
     *
     * @param text 文本内容
     * @return 检测结果
     */
    public TextModerationResponse test(String text){
        // 构建令牌
        Credential credential = new Credential(secretId, secretKey);
        // 创建客户端
        TmsClient client = new TmsClient(credential, region);
        // 将文本内容转为 Base64 编码
        String base64Content = Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
        
        // 创建请求
        TextModerationRequest request = new TextModerationRequest();
        request.setContent(base64Content);  // 使用 Base64 编码后的内容
        request.setBizType(bizType);
        request.setDataId("test");
        
        try {
            log.debug("文本内容安全检测：原文长度={}, Base64长度={}", text.length(), base64Content.length());
            return client.TextModeration(request);
        } catch (TencentCloudSDKException e) {
            log.error("文本内容安全检测失败：{}", e.getMessage(), e);
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR, "文本内容安全检测失败：" + e.getMessage());
        }
    }

    /**
     * 审核帖子内容（统一入口）
     * <p>
     * 审核规则：
     * 1. 提取帖子中的文本内容（标题、纯文本、文本块）
     * 2. 调用腾讯云文本审核接口
     * 3. 根据审核结果返回对应的事件枚举
     * <p>
     * 返回事件说明：
     * - APPROVE: 审核通过，可以正常展示
     * - BLOCK: 内容违规，直接屏蔽
     * - MANUAL_REVIEW: 疑似违规，需要人工复核
     *
     * @param postEntity 帖子实体
     * @return 审核结果事件枚举
     */
    public PostEventEnum moderatePost(PostEntity postEntity) {
        if (postEntity == null) {
            log.warn("帖子实体为空，默认返回人工复核事件");
            return PostEventEnum.MANUAL_REVIEW;
        }

        try {
            // 1. 提取所有需要审核的文本内容
            String contentToModerate = extractTextContent(postEntity);
            
            // 如果没有文本内容，则只审核图片和视频（TODO）
            if (!StringUtils.hasText(contentToModerate)) {
                log.debug("帖子ID={} 没有文本内容，跳过文本审核", postEntity.getId());
                // TODO: 实现图片和视频审核
                return PostEventEnum.APPROVE;
            }

            // 2. 调用文本审核
            TextModerationResponse response = moderateText(contentToModerate, 
                    "post_" + postEntity.getId());

            // 3. 解析审核结果
            return parseTextModerationResult(response, postEntity.getId());

        } catch (Exception e) {
            log.error("帖子审核失败，帖子ID={}，错误信息：{}", postEntity.getId(), e.getMessage(), e);
            // 审核异常时，返回人工复核事件，确保安全
            return PostEventEnum.MANUAL_REVIEW;
        }
    }

    /**
     * 提取帖子中所有需要审核的文本内容
     *
     * @param postEntity 帖子实体
     * @return 拼接后的文本内容
     */
    private String extractTextContent(PostEntity postEntity) {
        StringBuilder sb = new StringBuilder();

        // 添加标题
        if (StringUtils.hasText(postEntity.getTitle())) {
            sb.append(postEntity.getTitle()).append("\n");
        }

        // 添加纯文本内容
        if (StringUtils.hasText(postEntity.getContent())) {
            sb.append(postEntity.getContent()).append("\n");
        }

        // 添加内容块中的文本内容
        if (!CollectionUtils.isEmpty(postEntity.getContentBlocks())) {
            List<String> textBlocks = postEntity.getContentBlocks().stream()
                    .filter(block -> block.getType() == ContentBlockTypeEnum.TEXT)
                    .map(ContentBlock::getContent)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());
            
            if (!textBlocks.isEmpty()) {
                sb.append(String.join("\n", textBlocks));
            }
        }

        return sb.toString().trim();
    }

    /**
     * 文本内容审核
     *
     * @param text   文本内容
     * @param dataId 数据ID（用于标识）
     * @return 审核结果
     */
    private TextModerationResponse moderateText(String text, String dataId) {
        // 构建令牌
        Credential credential = new Credential(secretId, secretKey);
        // 创建客户端
        TmsClient client = new TmsClient(credential, region);
        // 将文本内容转为 Base64 编码
        String base64Content = Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));

        // 创建请求
        TextModerationRequest request = new TextModerationRequest();
        request.setContent(base64Content);
        request.setBizType(bizType);
        request.setDataId(dataId);

        try {
            log.debug("文本内容审核，DataId={}，原文长度={}", dataId, text.length());
            return client.TextModeration(request);
        } catch (TencentCloudSDKException e) {
            log.error("文本内容审核失败，DataId={}，错误：{}", dataId, e.getMessage(), e);
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR, "文本内容审核失败：" + e.getMessage());
        }
    }

    /**
     * 解析文本审核结果
     * <p>
     * 腾讯云审核结果说明：
     * - Suggestion=Pass: 建议通过，内容正常
     * - Suggestion=Block: 建议屏蔽，内容违规
     * - Suggestion=Review: 建议人工复核，疑似违规
     *
     * @param response 腾讯云审核响应
     * @param postId   帖子ID
     * @return 对应的事件枚举
     */
    private PostEventEnum parseTextModerationResult(TextModerationResponse response, Long postId) {
        if (response == null) {
            log.warn("审核响应为空，帖子ID={}，默认返回人工复核", postId);
            return PostEventEnum.MANUAL_REVIEW;
        }

        String suggestion = response.getSuggestion();
        log.info("帖子审核完成，帖子ID={}，审核建议={}", postId, suggestion);

        // 根据腾讯云的建议返回对应的事件
        switch (suggestion) {
            case "Pass":
                return PostEventEnum.APPROVE;
            case "Block":
                log.warn("帖子内容违规，帖子ID={}，标签={}", postId, response.getLabel());
                return PostEventEnum.BLOCK;
            case "Review":
                log.warn("帖子疑似违规，需要人工复核，帖子ID={}，标签={}", postId, response.getLabel());
                return PostEventEnum.MANUAL_REVIEW;
            default:
                log.warn("未知的审核建议：{}，帖子ID={}，默认返回人工复核", suggestion, postId);
                return PostEventEnum.MANUAL_REVIEW;
        }
    }

    // TODO: 实现图片审核
    // public PostEventEnum moderateImage(String imageUrl) {
    //     // 调用腾讯云图片内容安全接口
    // }

    // TODO: 实现视频审核
    // public PostEventEnum moderateVideo(String videoUrl) {
    //     // 调用腾讯云视频内容安全接口
    // }
}

