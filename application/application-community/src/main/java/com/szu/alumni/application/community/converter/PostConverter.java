package com.szu.alumni.application.community.converter;

import cn.hutool.core.util.StrUtil;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.entity.post.PostEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 帖子实体转换器
 * 负责 Entity 和 VO 之间的转换
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class PostConverter {

    /**
     * 将 PostEntity 转换为 PostResponse（列表用）
     * 
     * @param post 帖子实体
     * @return 帖子视图对象
     */
    public PostResponse toVO(PostEntity post) {
        if (post == null) {
            return null;
        }

        // 生成内容摘要
        String contentPreview = generateContentPreview(post.getContent(), post.getContentBlocks());

        // 获取第一张图片
        String firstImage = getFirstImage(post.getContentBlocks());

        return PostResponse.builder()
                .postId(post.getId())
                .userId(post.getUserId())
                .classId(post.getClassId())
                .title(post.getTitle())
                .contentPreview(contentPreview)
                .firstImage(firstImage)
                .imageCount(post.getImageCount() != null ? post.getImageCount() : 0)
                .videoCount(post.getVideoCount() != null ? post.getVideoCount() : 0)
                .location(post.getLocation())
                .postType(post.getPostType())
                .isTop(post.getIsTop() != null && post.getIsTop() == 1)
                .viewCount(post.getViewCount() != null ? post.getViewCount() : 0)
                .likeCount(post.getLikeCount() != null ? post.getLikeCount() : 0)
                .commentCount(post.getCommentCount() != null ? post.getCommentCount() : 0)
                .shareCount(post.getShareCount() != null ? post.getShareCount() : 0)
                .createTime(post.getCreateTime() != null ? post.getCreateTime().toString() : null)
                .build();
    }

    /**
     * 将 PostEntity 转换为 PostDetailResponse（详情用）
     * 
     * @param post 帖子实体
     * @return 帖子详情视图对象
     */
    public PostDetailResponse toDetailVO(PostEntity post) {
        if (post == null) {
            return null;
        }

        return PostDetailResponse.builder()
                .postId(post.getId())
                .userId(post.getUserId())
                .classId(post.getClassId())
                .title(post.getTitle())
                .contentBlocks(post.getContentBlocks())
                .location(post.getLocation())
                .longitude(post.getLongitude())
                .latitude(post.getLatitude())
                .postType(post.getPostType())
                .isTop(post.getIsTop() != null && post.getIsTop() == 1)
                .topTime(post.getTopTime() != null ? post.getTopTime().toString() : null)
                .viewCount(post.getViewCount() != null ? post.getViewCount() : 0)
                .likeCount(post.getLikeCount() != null ? post.getLikeCount() : 0)
                .commentCount(post.getCommentCount() != null ? post.getCommentCount() : 0)
                .shareCount(post.getShareCount() != null ? post.getShareCount() : 0)
                .imageCount(post.getImageCount() != null ? post.getImageCount() : 0)
                .videoCount(post.getVideoCount() != null ? post.getVideoCount() : 0)
                .status(post.getStatus())
                .createTime(post.getCreateTime() != null ? post.getCreateTime().toString() : null)
                .updateTime(post.getUpdateTime() != null ? post.getUpdateTime().toString() : null)
                .build();
    }

    /**
     * 批量转换 PostEntity 列表为 PostResponse 列表
     * 
     * @param posts 帖子实体列表
     * @return 帖子视图对象列表
     */
    public List<PostResponse> toVOList(List<PostEntity> posts) {
        if (posts == null || posts.isEmpty()) {
            return List.of();
        }
        return posts.stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    /**
     * 生成内容摘要（最多100字符）
     * 
     * @param content 纯文本内容
     * @param contentBlocks 内容块列表
     * @return 内容摘要
     */
    private String generateContentPreview(String content, List<ContentBlock> contentBlocks) {
        // 优先使用纯文本内容
        if (StrUtil.isNotBlank(content)) {
            if (content.length() > 100) {
                return content.substring(0, 100) + "...";
            }
            return content;
        }

        // 如果没有纯文本，从内容块中提取文本
        if (contentBlocks != null && !contentBlocks.isEmpty()) {
            String preview = contentBlocks.stream()
                    .filter(block -> "text".equals(block.getType()) && StrUtil.isNotBlank(block.getContent()))
                    .map(ContentBlock::getContent)
                    .collect(Collectors.joining(" "));
            
            if (StrUtil.isNotBlank(preview)) {
                if (preview.length() > 100) {
                    return preview.substring(0, 100) + "...";
                }
                return preview;
            }
        }

        return "";
    }

    /**
     * 获取第一张图片的缩略图URL
     * 
     * @param contentBlocks 内容块列表
     * @return 第一张图片的缩略图URL
     */
    private String getFirstImage(List<ContentBlock> contentBlocks) {
        if (contentBlocks == null || contentBlocks.isEmpty()) {
            return null;
        }

        return contentBlocks.stream()
                .filter(block -> "image".equals(block.getType()))
                .findFirst()
                .map(block -> StrUtil.isNotBlank(block.getThumbnail()) ? block.getThumbnail() : block.getUrl())
                .orElse(null);
    }
}

