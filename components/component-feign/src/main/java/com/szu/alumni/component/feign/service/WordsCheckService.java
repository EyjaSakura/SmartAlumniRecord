package com.szu.alumni.component.feign.service;

import com.szu.alumni.component.common.dto.wordscheck.request.WordsCheckRequest;
import com.szu.alumni.component.common.dto.wordscheck.response.WordsCheckResponse;
import com.szu.alumni.component.common.enums.SensitiveWordLevelEnum;
import com.szu.alumni.component.feign.client.workscheck.WordsCheckClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

/**
 * 敏感词检测服务
 * 封装敏感词检测API调用，自动注入API Key
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RefreshScope
@RequiredArgsConstructor
public class WordsCheckService {

    private final WordsCheckClient wordsCheckClient;

    /**
     * API密钥，从Nacos配置中心获取
     * 支持热更新，修改配置后无需重启服务
     */
    @Value("${wordscheck.api.key:}")
    private String apiKey;

    /**
     * 检测文本中的敏感词
     * 
     * @param content 需要检测的文本内容
     * @return 检测结果
     */
    public SensitiveWordLevelEnum checkWords(String content) {
        log.info("开始检测敏感词，内容长度: {}", content != null ? content.length() : 0);
        
        WordsCheckRequest request = WordsCheckRequest.builder()
                .key(apiKey)
                .content(content)
                .build();
        
        try {
            WordsCheckResponse response = wordsCheckClient.checkWords(request);

            // 调用成功
            if (response.isSuccess()) {
                // 存在敏感词
                if (response.hasSensitiveWords()) {
                    log.warn("检测到敏感词，数量: {}", response.getWordList().size());
                    
                    // 找出最高级别的敏感词
                    SensitiveWordLevelEnum maxLevel = response.getWordList().stream()
                            .map(word -> SensitiveWordLevelEnum.fromValue(word.getLevel()))
                            .filter(level -> level != null)
                            .max((l1, l2) -> {
                                // 按枚举顺序比较：NONE < LOW < MEDIUM < HIGH
                                return Integer.compare(l1.ordinal(), l2.ordinal());
                            })
                            .orElse(SensitiveWordLevelEnum.LOW);
                    
                    log.info("最高敏感词等级: {}", maxLevel.getValue());
                    return maxLevel;
                } else {
                    // 未检测到敏感词
                    return SensitiveWordLevelEnum.NONE;
                }
            } else {
                log.error("敏感词检测失败，错误码: {}, 错误信息: {}", response.getCode(), response.getMsg());
                return SensitiveWordLevelEnum.LOW;
            }
        } catch (Exception e) {
            log.error("调用敏感词检测API失败", e);
            throw e;
        }
    }
}

