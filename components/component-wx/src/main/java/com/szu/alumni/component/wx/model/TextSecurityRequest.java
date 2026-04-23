package com.szu.alumni.component.wx.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文本内容安全检测请求（业务层）
 *
 * @author SmartAlumniRecord
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TextSecurityRequest {

    /**
     * 待检测的文本内容
     */
    private String content;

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
