package com.szu.alumni.component.retrofit.client.tencent;

import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.ims.v20201229.ImsClient;
import com.tencentcloudapi.ims.v20201229.models.ImageModerationRequest;
import com.tencentcloudapi.ims.v20201229.models.ImageModerationResponse;
import com.tencentcloudapi.tms.v20200713.TmsClient;
import com.tencentcloudapi.tms.v20200713.models.TextModerationRequest;
import com.tencentcloudapi.tms.v20200713.models.TextModerationResponse;
import com.tencentcloudapi.vm.v20200709.VmClient;
import com.tencentcloudapi.vm.v20200709.models.CreateVideoModerationTaskRequest;
import com.tencentcloudapi.vm.v20200709.models.CreateVideoModerationTaskResponse;
import com.tencentcloudapi.vm.v20200709.models.TaskInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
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
        // TODO:没有额度暂时这样
        return PostEventEnum.APPROVE;
        /*if (postEntity == null) {
            log.warn("帖子实体为空，默认返回人工复核事件");
            return PostEventEnum.MANUAL_REVIEW;
        }
        // 数据ID
        String dataId = "post_" + postEntity.getId();

        try {
            // 1. 存储结果
            Set<String> resultSet = new HashSet<>();

            // 2. 调用文本审核
            // 2.1 提取所有需要审核的文本内容
            String contentToModerate = postEntity.getTitle() + " " + postEntity.getContent();
            // 2.2 调用文本审核接口
            TextModerationResponse response = moderateText(contentToModerate, dataId);
            if (response != null) {
                resultSet.add(response.getSuggestion());
            }

            // 3. 调用图片审核
            // 3.1 提取所有图片
            Set<String> imageUrls = postEntity.getContentBlocks().stream()
                    .filter(block -> ContentBlockTypeEnum.IMAGE == block.getType())
                    .map(ContentBlock::getUrl)
                    .collect(Collectors.toSet());
            imageUrls.add(postEntity.getCover());
            // 3.2 调用图片审核接口
            for (String imageUrl : imageUrls) {
                // 如果发现已经有违规结果，则直接返回
                if (resultSet.contains("Block")) {
                    return parseModerationResult(resultSet, postEntity.getId());
                }
                ImageModerationResponse imageModerationResponse = moderateImage(imageUrl, dataId);
                if (imageModerationResponse != null) {
                    resultSet.add(imageModerationResponse.getSuggestion());
                }
            }

            // 4. 调用视频检测(异步调用，结果通过定时任务去调用) TODO: 定时队列复查视频内容审核结果
//            TaskInput[] taskInputs = postEntity.getContentBlocks().stream()
//                    .filter(block -> ContentBlockTypeEnum.VIDEO == block.getType())
//                    .map(block -> {
//                        StorageInfo storageInfo = new StorageInfo();
//                        storageInfo.setType("URL");
//                        storageInfo.setUrl(block.getUrl());
//                        TaskInput taskInput = new TaskInput();
//                        taskInput.setDataId("post_" + postEntity.getId() + "_" + block.getOrder());
//                        taskInput.setInput(storageInfo);
//                        return taskInput;
//                    }).toArray(TaskInput[]::new);
//            CreateVideoModerationTaskResponse videoModerationTaskResponse = moderateVideo(taskInputs, dataId);

            return parseModerationResult(resultSet, postEntity.getId());
        } catch (Exception e) {
            log.error("帖子审核失败，帖子ID={}，错误信息：{}", postEntity.getId(), e.getMessage(), e);
            // 审核异常时，返回人工复核事件，确保安全
            return PostEventEnum.MANUAL_REVIEW;
        }*/
    }


    /**
     * 文本内容审核
     *
     * @param text   文本内容
     * @param dataId 数据ID（用于标识）
     * @return 审核结果
     */
    private TextModerationResponse moderateText(String text, String dataId) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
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
            throw new BusinessException("文本内容审核失败");
        }
    }

    /**
     * 图片内容审核
     */
    public ImageModerationResponse moderateImage(String imageUrl, String dataId) {
        if (!StringUtils.hasText(imageUrl)) {
            return null;
        }
        // 构建令牌
        Credential credential = new Credential(secretId, secretKey);
        // 创建客户端
        ImsClient client = new ImsClient(credential, region);

        // 创建请求
        ImageModerationRequest request = new ImageModerationRequest();
        request.setBizType(bizType);
        request.setDataId(dataId);
        request.setFileUrl(imageUrl);
        request.setInterval(3L);
        request.setMaxFrames(400L);

        // 调用图片审核
        try {
            return client.ImageModeration(request);
        } catch (TencentCloudSDKException e) {
            log.error("图片内容审核失败，DataId={}，错误：{}", dataId, e.getMessage(), e);
            throw new BusinessException("图片内容审核失败");
        }
    }

    /**
     * 视频内容审核
     */
    public CreateVideoModerationTaskResponse moderateVideo(TaskInput[] tasks, String dataId) {
        if (tasks == null) {
            return null;
        }
        // 构建令牌
        Credential credential = new Credential(secretId, secretKey);
        // 创建客户端
        VmClient client = new VmClient(credential, region);
        // 创建请求
        CreateVideoModerationTaskRequest request = new CreateVideoModerationTaskRequest();
        request.setBizType(bizType);
        request.setTasks(tasks);
        request.setType("VIDEO");

        try {
            return client.CreateVideoModerationTask(request);
        } catch (TencentCloudSDKException e) {
            log.error("视频内容审核失败，DataId={}，错误：{}", dataId, e.getMessage(), e);
            throw new BusinessException("视频内容审核失败");
        }
    }

    /**
     * 解析审核结果
     * <p>
     * 腾讯云审核结果说明：
     * - Suggestion=Pass: 建议通过，内容正常
     * - Suggestion=Block: 建议屏蔽，内容违规
     * - Suggestion=Review: 建议人工复核，疑似违规
     *
     * @param suggestionList 腾讯云审核响应意见集合
     * @param postId   帖子ID
     * @return 对应的事件枚举
     */
    private PostEventEnum parseModerationResult(Set<String> suggestionList, Long postId) {
        if (suggestionList == null || suggestionList.isEmpty()) {
            log.warn("帖子内容无审核结果，帖子ID={}，默认返回人工复核", postId);
            return PostEventEnum.MANUAL_REVIEW;
        }

        log.info("帖子审核完成，帖子ID={}，审核建议={}", postId, suggestionList);

        if (suggestionList.contains("Block")) {
            return PostEventEnum.BLOCK;
        } else if (suggestionList.contains("Review")) {
            return PostEventEnum.MANUAL_REVIEW;
        } else if (suggestionList.contains("Pass")) {
            return PostEventEnum.APPROVE;
        } else {
            log.warn("未知的审核建议，帖子ID={}，默认返回人工复核", postId);
            return PostEventEnum.MANUAL_REVIEW;
        }
    }
}

