//package com.szu.alumni.component.common.dto.tencent.request;
//
//import com.fasterxml.jackson.annotation.JsonProperty;
//import io.swagger.v3.oas.annotations.media.Schema;
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
///**
// * 文本内容安全检测请求
// *
// * @author SZU Alumni Team
// */
//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//@Schema(description = "文本内容安全检测请求")
//public class TextModerationRequest {
//
//    @Schema(description = "待检测的文本内容，需为UTF-8编码并以Base64格式传入", required = true)
//    @JsonProperty("Content")
//    private String content;
//
//    @Schema(description = "识别策略编号，需在控制台获取", example = "TencentCloudDefault")
//    @JsonProperty("BizType")
//    private String bizType;
//
//    @Schema(description = "数据ID，用于标识和管理数据，可由英文字母、数字、_-@#组成，长度不超过64个字符")
//    @JsonProperty("DataId")
//    private String dataId;
//
//    @Schema(description = "用户信息，传入后可增强甄别有违规风险的发布者账号")
//    @JsonProperty("User")
//    private UserInfo user;
//
//    @Schema(description = "设备信息，传入后可增强甄别有违规风险的发布者设备")
//    @JsonProperty("Device")
//    private DeviceInfo device;
//
//    @Schema(description = "Content字段的原始语种，zh:中文(推荐)，en:纯英文", example = "zh")
//    @JsonProperty("SourceLanguage")
//    private String sourceLanguage;
//
//    @Schema(description = "服务类型，TEXT:内容安全，TEXT_AIGC:AI生成识别", example = "TEXT")
//    @JsonProperty("Type")
//    private String type;
//
//    @Schema(description = "适用于上下文关联审核场景，通过该字段关联会话")
//    @JsonProperty("SessionId")
//    private String sessionId;
//
//    /**
//     * 用户信息
//     */
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    @Schema(description = "用户信息")
//    public static class UserInfo {
//
//        @Schema(description = "用户账号ID")
//        @JsonProperty("UserId")
//        private String userId;
//
//        @Schema(description = "用户昵称")
//        @JsonProperty("Nickname")
//        private String nickname;
//
//        @Schema(description = "账号类型，1:微信uin，2:QQ号，3:微信群uin，4:qq群号，5:微信openid，6:QQopenid，7:其它string")
//        @JsonProperty("AccountType")
//        private Integer accountType;
//
//        @Schema(description = "用户性别，0:未知，1:男，2:女")
//        @JsonProperty("Gender")
//        private Integer gender;
//
//        @Schema(description = "用户年龄")
//        @JsonProperty("Age")
//        private Integer age;
//
//        @Schema(description = "用户等级，默认0")
//        @JsonProperty("Level")
//        private Integer level;
//
//        @Schema(description = "手机号")
//        @JsonProperty("Phone")
//        private String phone;
//    }
//
//    /**
//     * 设备信息
//     */
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    @Schema(description = "设备信息")
//    public static class DeviceInfo {
//
//        @Schema(description = "设备指纹Token")
//        @JsonProperty("DeviceToken")
//        private String deviceToken;
//
//        @Schema(description = "设备指纹ID")
//        @JsonProperty("DeviceId")
//        private String deviceId;
//
//        @Schema(description = "设备类型，1:Android，2:iOS")
//        @JsonProperty("DeviceType")
//        private Integer deviceType;
//
//        @Schema(description = "设备名称")
//        @JsonProperty("DeviceName")
//        private String deviceName;
//    }
//}
//
