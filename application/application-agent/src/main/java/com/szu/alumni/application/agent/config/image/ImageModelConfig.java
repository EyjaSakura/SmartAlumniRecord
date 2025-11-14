package com.szu.alumni.application.agent.config.image;

import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;

/**
 * 文生图片模型配置
 */
public class ImageModelConfig {
    // 模型名称
    private static final String IMAGE_MODEL = "wanx2.1-t2i-turbo";

    // DashScopeImageOptions对象
    private static final DashScopeImageOptions dashScopeImageOptions;

    static {
        dashScopeImageOptions = DashScopeImageOptions.builder()
                .withModel(IMAGE_MODEL)  // 指定模型
                .withN(1)              // 示例：默认生成1张
                .build();
    }
    public static DashScopeImageOptions getDashScopeImageOptions() {
        return dashScopeImageOptions;
    }
}
