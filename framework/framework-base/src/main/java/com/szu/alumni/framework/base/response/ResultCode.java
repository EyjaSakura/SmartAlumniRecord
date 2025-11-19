package com.szu.alumni.framework.base.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 * 定义系统中所有可能的响应状态码
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 客户端错误
     */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "权限不足，拒绝访问"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    CONFLICT(409, "资源冲突"),
    VALIDATION_FAILED(422, "参数校验失败"),

    /**
     * 服务端错误
     */
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    /**
     * 业务错误
     */
    BUSINESS_ERROR(1000, "业务处理失败"),
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    TOKEN_EXPIRED(1004, "Token已过期"),
    TOKEN_INVALID(1005, "Token无效"),
    USERNAME_OR_PASSWORD_MISTAKE(1006, "用户名或者密码错误"),
    USER_NOT_ENABLE(1007, "用户未启用"),
    USERNAME_OR_PASSWORD_NULL(1008, "用户名和密码都不能为空"),
    WX_MP_CODE_NULL(1008, "微信小程序登录凭证不能为空"),
    ROLE_NOT_FOUND(1009, "角色不存在"),
    PERMISSION_NOT_FOUND(1010, "权限不足"),
    NO_LOGIN(1011, "用户未登录，请先登录"),
    ALREADY_LOGGED_IN(1012, "当前设备已登录，请勿重复登录"),
    BASE_ROLE_CANNOT_BE_DELETED(1013, "基础角色无法删除"),


    /**
     * 数据库错误
     */
    DATABASE_ERROR(2000, "数据库操作失败"),
    DATA_NOT_FOUND(2001, "数据不存在"),
    DATA_ALREADY_EXISTS(2002, "数据已存在"),
    
    /**
     * 第三方服务错误
     */
    THIRD_PARTY_ERROR(3000, "第三方服务调用失败"),
    OSS_UPLOAD_ERROR(3001, "文件上传失败"),
    AI_SERVICE_ERROR(3002, "AI服务调用失败");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 消息
     */
    private final String message;
}

