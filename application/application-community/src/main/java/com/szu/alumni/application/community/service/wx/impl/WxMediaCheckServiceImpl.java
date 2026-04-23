package com.szu.alumni.application.community.service.wx.impl;

import cn.hutool.json.JSONUtil;
import com.szu.alumni.application.community.service.wx.WxMediaCheckService;
import com.szu.alumni.component.common.entity.user.UserAvatarAuditEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.entity.wechat.WechatAsyncCheckEntity;
import com.szu.alumni.component.common.enums.AvatarAuditStatus;
import com.szu.alumni.component.common.enums.WechatCheckEnum;
import com.szu.alumni.component.common.enums.WechatCheckStatusEnum;
import com.szu.alumni.component.repository.dao.user.UserAvatarAuditDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.repository.dao.wechat.WechatAsyncCheckDao;
import com.szu.alumni.component.wx.model.WxMediaCheckPushResult;
import com.szu.alumni.component.wx.model.WxMediaCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 微信多媒体内容检测服务实现类
 * 处理微信服务器推送的内容安全检测结果
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxMediaCheckServiceImpl implements WxMediaCheckService {

    private final UserDao userDao;
    private final UserAvatarAuditDao userAvatarAuditDao;
    private final WechatAsyncCheckDao wechatAsyncCheckDao;

    /**
     * 处理微信内容安全检测推送结果
     * 
     * @param pushResult 微信推送结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processPush(WxMediaCheckPushResult pushResult) {
        log.info("开始处理微信内容安全检测推送：traceId={}, appId={}", 
                pushResult.getTraceId(), pushResult.getAppid());
        
        // 1. 检查错误码，仅当 errcode 为 0 时结果有效
        if (pushResult.getErrcode() != null && pushResult.getErrcode() != 0) {
            log.error("微信检测结果错误：errcode={}, traceId={}", pushResult.getErrcode(), pushResult.getTraceId());
            // 标记为回调失败
            updateWechatCheckStatus(pushResult.getTraceId(), WechatCheckStatusEnum.FAILED, JSONUtil.toJsonStr(pushResult));
            return;
        }
        
        // 2. 获取检测结果
        WxMediaCheckResult result = pushResult.getResult();
        if (result == null) {
            log.error("检测结果为空，traceId={}", pushResult.getTraceId());
            updateWechatCheckStatus(pushResult.getTraceId(), WechatCheckStatusEnum.FAILED, JSONUtil.toJsonStr(pushResult));
            return;
        }
        
        String suggest = result.getSuggest();
        Integer label = result.getLabel();
        
        log.info("检测结果：suggest={}, label={}, traceId={}", suggest, label, pushResult.getTraceId());
        
        // 3. 查询微信异步检测记录
        WechatAsyncCheckEntity wechatCheck = wechatAsyncCheckDao.getByTraceId(pushResult.getTraceId());
        if (wechatCheck == null) {
            log.error("未找到微信检测记录，traceId={}", pushResult.getTraceId());
            return;
        }
        
        // 4. 根据业务类型处理不同的逻辑
        String bizType = wechatCheck.getBizType();
        Long bizId = wechatCheck.getBizId();
        
        if (WechatCheckEnum.AVATAR.getCode().equals(bizType)) {
            // 处理头像审核
            processAvatarAudit(bizId, suggest, label, pushResult);
        } else {
            log.warn("未知的业务类型：bizType={}, traceId={}", bizType, pushResult.getTraceId());
        }
        
        // 5. 更新微信检测记录状态
        WechatCheckStatusEnum status = "pass".equals(suggest) ? 
                WechatCheckStatusEnum.FINISHED : WechatCheckStatusEnum.FINISHED;
        updateWechatCheckStatus(pushResult.getTraceId(), status, JSONUtil.toJsonStr(pushResult));
    }
    
    /**
     * 处理头像审核结果
     * 
     * @param bizId 业务 ID（头像审核记录 ID）
     * @param suggest 检测建议（pass/risky/review）
     * @param label 命中标签
     * @param pushResult 微信推送结果
     */
    private void processAvatarAudit(Long bizId, String suggest, Integer label, WxMediaCheckPushResult pushResult) {
        log.info("处理头像审核结果：bizId={}, suggest={}, label={}", bizId, suggest, label);
        
        // 查询头像审核记录
        UserAvatarAuditEntity avatarAudit = userAvatarAuditDao.getById(bizId);
        if (avatarAudit == null) {
            log.error("未找到头像审核记录，bizId={}", bizId);
            return;
        }
        
        // 只有 pass 才表示通过
        if ("pass".equals(suggest)) {
            // 审核通过
            log.info("头像审核通过：bizId={}, userId={}", bizId, avatarAudit.getUserId());
            avatarAudit.setStatus(AvatarAuditStatus.PASS.getValue());
            avatarAudit.setAuditTime(LocalDateTime.now());

            UserEntity user = userDao.getById(avatarAudit.getUserId());
            user.setAvatar(avatarAudit.getTempAvatar());
            userDao.updateById(user);
        } else{
            // 审核不通过（违规）
            log.warn("头像审核不通过（违规）：bizId={}, userId={}, label={}", bizId, avatarAudit.getUserId(), label);
            avatarAudit.setStatus(AvatarAuditStatus.RISKY.getValue());
            avatarAudit.setAuditTime(LocalDateTime.now());
            // 重置 closed 为 0，让用户看到违规提示
            avatarAudit.setClosed(0);
        }
        
        // 更新头像审核记录
        userAvatarAuditDao.updateById(avatarAudit);
    }
    
    /**
     * 更新微信检测记录状态
     * 
     * @param traceId 微信 traceId
     * @param status 状态
     * @param resultJson 结果 JSON
     */
    private void updateWechatCheckStatus(String traceId, WechatCheckStatusEnum status, String resultJson) {
        WechatAsyncCheckEntity wechatCheck = wechatAsyncCheckDao.getByTraceId(traceId);
        if (wechatCheck != null) {
            wechatCheck.setStatus(status.getCode());
            wechatCheck.setResultJson(resultJson);
            wechatAsyncCheckDao.updateById(wechatCheck);
            log.info("更新微信检测记录状态：traceId={}, status={}", traceId, status);
        }
    }
}
