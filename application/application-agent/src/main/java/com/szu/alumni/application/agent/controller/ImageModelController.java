package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.config.image.ImageModelConfig;
import jakarta.annotation.Resource;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageModelController {
//    @Resource
//    private DashScopeImageOptions dashScopeImageOptions;

    @Resource
    private ImageModel imageModel;

    @GetMapping("/generateImage")
    public String generateImage(String prompt) {
        // 创建 图片提示词模板
        ImagePrompt imagePrompt = new ImagePrompt(prompt, ImageModelConfig.getDashScopeImageOptions());
        return imageModel.call(imagePrompt)
                .getResult()
                .getOutput()
                .getUrl();
    }
}
