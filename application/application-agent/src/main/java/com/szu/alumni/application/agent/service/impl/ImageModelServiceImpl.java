package com.szu.alumni.application.agent.service.impl;


import com.szu.alumni.application.agent.config.image.ImageModelConfig;
import com.szu.alumni.application.agent.service.ImageModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImageModelServiceImpl implements ImageModelService {

    private final ImageModel imageModel;

    @Override
    public String generateImage(String prompt) {
        // 创建 图片提示词模板
        ImagePrompt imagePrompt = new ImagePrompt(prompt, ImageModelConfig.getDashScopeImageOptions());
        return imageModel.call(imagePrompt)
                .getResult()
                .getOutput()
                .getUrl();
    }
}
