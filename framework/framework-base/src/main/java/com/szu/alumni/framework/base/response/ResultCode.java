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
    SYSTEM_ERROR(500, "系统错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    /**
     * 业务错误
     */
    BUSINESS_ERROR(1000, "业务处理失败%s"),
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
    TEXT_CONTENT_NOT_SAFE(1014, "上传内容包含违规内容"),


    // 发帖错误
    POST_NOT_FOUND(1100, "帖子不存在"),
    POST_ALREADY_EXISTS(1101, "帖子已存在"),
    POST_NOT_AUTHORIZED(1102, "无权限操作此帖子"),
    POST_NOT_AUTHORIZED_TO_COMMENT(1103, "无权限评论此帖子"),
    POST_NOT_AUTHORIZED_TO_LIKE(1104, "无权限点赞此帖子"),
    POST_NOT_AUTHORIZED_TO_SHARE(1105, "无权限分享此帖子"),
    POST_NOT_AUTHORIZED_TO_DELETE(1106, "无权限删除此帖子"),
    POST_NOT_AUTHORIZED_TO_EDIT(1107, "无权限编辑此帖子"),
    POST_NOT_AUTHORIZED_TO_VIEW(1108, "无权限查看此帖子"),
    POST_NOT_AUTHORIZED_TO_TOP(1109, "无权限置顶此帖子"),
    POST_NOT_AUTHORIZED_TO_UNTOP(1110, "无权限取消置顶此帖子"),
    POST_SAVE_ERROR(1111, "帖子保存失败"),
    POST_DELETE_ERROR(1112, "帖子删除失败"),
    POST_UPDATE_ERROR(1113, "帖子更新失败：%s"),
    POST_ALREADY_LIKED(1114, "您已经点过赞了"),
    POST_LIKE_ERROR(1115, "点赞失败"),
    POST_NOT_LIKED(1116, "您还没有点赞"),
    POST_UNLIKE_ERROR(1117, "取消点赞失败"),
    POST_MY_LIKE_ERROR(1118, "获取我的点赞帖子失败"),
    POST_BLOCKED(1199, "帖子被屏蔽"),
    POST_AUDITING(1119, "帖子审核中"),
    POST_DELETED(1120, "帖子已删除"),
    POST_PUBLISH_FAIL(1124, "帖子发布失败：%s"),
    POST_PUBLISH_ADMIN_USER_ERROR(1124, "发帖的特定用户有误"),
    POST_ALREADY_TIPPED(1140, "您已经打赏过该帖子"),
    POST_CANNOT_TIP_SELF(1141, "不能打赏自己的帖子"),
    POST_TIP_AMOUNT_INVALID(1142, "打赏金额不合法"),
    POST_NOT_SCORE_POST(1143, "该帖子不是积分帖"),
    POST_ALREADY_UNLOCKED(1144, "您已经解锁过该帖子"),
    POST_CANNOT_UNLOCK_SELF(1145, "不能解锁自己的帖子"),

    // 评论错误
    COMMENT_NOT_FOUND(1121, "评论不存在"),
    COMMENT_SAVE_ERROR(1122, "评论保存失败"),
    COMMENT_DELETE_ERROR(1123, "评论删除失败"),
    COMMENT_NOT_AUTHORIZED_TO_DELETE(1124, "无权限删除此评论"),
    COMMENT_DELETE_TIMEOUT(1125, "评论发布超过2分钟，无法撤销"),
    COMMENT_ALREADY_LIKED(1126, "您已经点过赞了"),
    COMMENT_LIKE_ERROR(1127, "评论点赞失败"),
    COMMENT_NOT_LIKED(1128, "您还没有点赞此评论"),
    COMMENT_UNLIKE_ERROR(1129, "评论取消点赞失败"),
    COMMENT_PARENT_NOT_FOUND(1130, "父评论不存在"),
    COMMENT_PARENT_MUST_BE_TOP_LEVEL(1131, "只能回复顶级评论"),
    COMMENT_CONTENT_EMPTY(1132, "评论内容不能为空"),
    COMMENT_IMAGES_EXCEED_LIMIT(1133, "评论图片最多3张"),
    COMMENT_CANNOT_TOP(1134,"无置顶权限"),
    COMMENT_TOP_LEVEL_ONLY(1135,"只能置顶一级评论"),
    COMMENT_CONTENT_ILLEGAL(1136, "评论内容包含违规内容"),

    // 地图位置错误
    LOCATION_NOT_FOUND(1200, "位置信息不存在"),
    LOCATION_SAVE_ERROR(1201, "位置保存失败"),
    LOCATION_UPDATE_ERROR(1202, "位置更新失败"),
    LOCATION_COORDINATE_INVALID(1203, "经纬度坐标不合法"),
    LOCATION_QUERY_ERROR(1204, "位置查询失败"),
    LOCATION_PRIVACY_UPDATE_ERROR(1205, "隐私设置更新失败"),
    LOCATION_ALREADY_EXISTS(1206, "位置信息已存在，请使用更新接口"),


    /**
     * 好友相关错误
     */
    FRIENDSHIP_EXIST(1300, "好友关系已存在"),
    FRIEND_REQUEST_NOT_FOUND(1301, "好友请求不存在"),
    FRIEND_REQUEST_NOT_YOURS(1302, "好友请求无处理权限"),
    FRIEND_REQUEST_STATUS_ERROR(1303, "好友请求状态错误"),
    FRIENDSHIP_NOT_FOUND(1304, "好友关系不存在"),
    /**
     * 数据库错误
     */
    DATABASE_ERROR(2000, "数据库操作失败"),
    DATA_NOT_FOUND(2001, "数据不存在"),
    DATA_ALREADY_EXISTS(2002, "数据已存在"),
    
    /**
     * 第三方服务错误
     */
    THIRD_PARTY_ERROR(3000, "第三方服务调用失败%s"),
    OSS_UPLOAD_ERROR(3001, "文件上传失败"),
    AI_SERVICE_ERROR(3002, "AI服务调用失败"),
    GET_ADMINISTRATIVE_DIVISION_ERROR(3003, "获取行政区划失败"),

    /**
     * 状态机错误
     */
    POST_STATE_MACHINE_ERROR(4000, "状态机处理失败%s"),
    POST_STATUS_ERROR(4001, "帖子审核失败：%s"),

    /**
     * 帖子模板配置错误（5000-5999）
     */
    // 模板配置错误
    TEMPLATE_NOT_FOUND(5000, "模板不存在"),
    TEMPLATE_CODE_EXISTS(5001, "模板编码已存在"),
    TEMPLATE_CREATE_ERROR(5002, "模板创建失败"),
    TEMPLATE_UPDATE_ERROR(5003, "模板更新失败"),
    TEMPLATE_DELETE_ERROR(5004, "模板删除失败"),
    TEMPLATE_HAS_FIELDS(5005, "该模板下存在字段配置，无法删除"),
    TEMPLATE_STATUS_UPDATE_ERROR(5006, "模板状态更新失败"),
    
    // 模板字段错误
    TEMPLATE_FIELD_NOT_FOUND(5100, "模板字段不存在"),
    TEMPLATE_FIELD_CODE_EXISTS(5101, "字段编码已存在"),
    TEMPLATE_FIELD_CREATE_ERROR(5102, "字段创建失败"),
    TEMPLATE_FIELD_UPDATE_ERROR(5103, "字段更新失败"),
    TEMPLATE_FIELD_DELETE_ERROR(5104, "字段删除失败"),
    TEMPLATE_FIELD_STATUS_UPDATE_ERROR(5105, "字段状态更新失败"),
    
    // 字段选项错误
    TEMPLATE_OPTION_NOT_FOUND(5200, "字段选项不存在"),
    TEMPLATE_OPTION_VALUE_EXISTS(5201, "选项值已存在"),
    TEMPLATE_OPTION_CREATE_ERROR(5202, "选项创建失败"),
    TEMPLATE_OPTION_UPDATE_ERROR(5203, "选项更新失败"),
    TEMPLATE_OPTION_DELETE_ERROR(5204, "选项删除失败"),
    TEMPLATE_OPTION_STATUS_UPDATE_ERROR(5205, "选项状态更新失败");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 消息
     */
    private final String message;
}

