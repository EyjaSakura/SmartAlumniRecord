package com.szu.alumni.component.common.dto.wordscheck.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 敏感词检测请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordsCheckRequest {
    
    /**
     * API密钥
     */
    private String key;
    
    /**
     * 需要检测的内容
     */
    private String content;
}

