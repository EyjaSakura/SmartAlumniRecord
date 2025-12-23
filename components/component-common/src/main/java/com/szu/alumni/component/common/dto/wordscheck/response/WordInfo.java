package com.szu.alumni.component.common.dto.wordscheck.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 敏感词信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordInfo {
    
    /**
     * 敏感词关键字
     */
    private String keyword;
    
    /**
     * 敏感词分类（如：谩骂、色情、政治等）
     */
    private String category;
    
    /**
     * 敏感词在文本中的位置（格式：起始位置-结束位置，如 "0-2"）
     */
    private String position;
    
    /**
     * 敏感词级别（高、中、低）
     * API 返回的是字符串类型
     */
    private String level;
}

