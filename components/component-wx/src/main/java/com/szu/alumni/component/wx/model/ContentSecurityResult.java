package com.szu.alumni.component.wx.model;

import lombok.Data;

/**
 * 内容安全检测结果枚举
 *
 * @author SmartAlumniRecord
 */
@Data
public class ContentSecurityResult {

    /**
     * 检测状态
     */
    private SecurityStatus status;

    /**
     * 违规标签（如果有）
     */
    private String label;

    /**
     * 置信度（0-100）
     */
    private Integer probability;

    /**
     * 检测建议说明
     */
    private String suggestion;

    /**
     * 安全状态枚举
     */
    public enum SecurityStatus {
        /**
         * 安全，通过
         */
        SAFE("安全"),

        /**
         * 违规，拒绝
         */
        RISKY("违规"),

        /**
         * 疑似违规，需要人工审核
         */
        REVIEW("待审核"),

        /**
         * 检测失败
         */
        ERROR("检测失败");

        private final String description;

        SecurityStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
