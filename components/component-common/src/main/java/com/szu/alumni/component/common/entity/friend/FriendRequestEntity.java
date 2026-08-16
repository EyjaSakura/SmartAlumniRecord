package com.szu.alumni.component.common.entity.friend;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 10:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("tb_friend_request")
@Accessors(chain = true)
@Schema(description = "好友请求实体")
public class FriendRequestEntity extends BaseEntity {

    @Schema(description = "发送方ID")
    private Long senderId;

    @Schema(description = "发送方真实姓名")
    private String senderRealName;

    @Schema(description = "接收方ID")
    private Long receiverId;

    @Schema(description = "请求消息")
    private String message;

    @Schema(description = "请求状态('PENDING' - 待处理,'ACCEPTED' - 已接受,'REJECTED' - 已拒绝,'EXPIRED' - 已过期,'CANCELLED' - 已撤销)")
    private String requestStatus;
}
