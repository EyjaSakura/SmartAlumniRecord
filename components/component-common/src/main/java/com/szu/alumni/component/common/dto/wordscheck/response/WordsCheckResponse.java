package com.szu.alumni.component.common.dto.wordscheck.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 敏感词检测响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordsCheckResponse {
    
    /**
     * 响应码（"0" 表示成功）
     */
    private String code;
    
    /**
     * 响应消息
     */
    private String msg;
    
    /**
     * 剩余调用次数
     */
    private String remain;
    
    /**
     * 替换后的字符串（敏感词被替换为***）
     */
    @JsonProperty("return_str")
    private String returnStr;
    
    /**
     * 检测到的敏感词列表
     */
    @JsonProperty("word_list")
    private List<WordInfo> wordList;
    
    /**
     * 是否检测成功
     */
    public boolean isSuccess() {
        return "0".equals(code);
    }
    
    /**
     * 是否包含敏感词
     */
    public boolean hasSensitiveWords() {
        return wordList != null && !wordList.isEmpty();
    }
}

