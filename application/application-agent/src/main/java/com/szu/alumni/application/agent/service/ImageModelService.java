package com.szu.alumni.application.agent.service;

/**
 * 图片模型服务
 */
public interface ImageModelService {
    /**
     * 生成图片
     * @param prompt
     * @return
     */
    String generateImage(String prompt);
}
