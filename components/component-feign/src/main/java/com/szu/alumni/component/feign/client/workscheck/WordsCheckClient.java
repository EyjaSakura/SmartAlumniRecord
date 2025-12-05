package com.szu.alumni.component.feign.client.workscheck;

import com.szu.alumni.component.common.dto.wordscheck.request.WordsCheckRequest;
import com.szu.alumni.component.common.dto.wordscheck.response.WordsCheckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 敏感词检测客户端
 * 用于调用第三方敏感词检测API
 * 
 * API文档：https://api.wordscheck.com
 * 
 * @author SmartAlumniRecord
 */
@FeignClient(
    name = "wordsCheckApi",
    url = "https://api.wordscheck.com",
    contextId = "wordsCheckClient",
    configuration = WordsCheckFeignConfig.class
)
public interface WordsCheckClient {

    /**
     * 检测文本中的敏感词
     * 
     * @param request 检测请求（包含key和content）
     * @return 检测结果，包含敏感词列表和替换后的文本
     */
    @PostMapping("/check")
    WordsCheckResponse checkWords(@RequestBody WordsCheckRequest request);
}

