package com.szu.alumni.component.wx.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多媒体内容安全检测请求（业务层）
 *
 * @author SmartAlumniRecord
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MediaSecurityRequest {

    /**
     * 媒体文件 URL
     */
    private String mediaUrl;

    /**
     * 媒体类型
     */
    private MediaType mediaType;

    /**
     * 场景类型
     */
    private SecurityScene scene;

    /**
     * 用户 ID（用于获取 openid）
     */
    private Long userId;

    /**
     * 用户 openid（如果已有）
     */
    private String openid;
}
