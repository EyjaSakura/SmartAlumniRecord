package com.szu.alumni.application.manager.service.team.impl.strategy;

import com.szu.alumni.component.common.dto.alumni.request.AlumniExcelRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;

import java.util.List;
import java.util.Map;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 12:58
 */
public interface AlumniImportStrategy {

    /**
     * 处理校友导入
     * @param alumni 校友信息
     * @param collegeNameIdMap 学院映射
     * @param classNameGradeIdMap 班级映射
     * @param errorLine 错误行号列表
     * @param errorMessages 错误信息列表
     */
    AlumniEntity process(AlumniExcelRequest alumni,
                         Map<String, Long> collegeNameIdMap,
                         Map<String, Long> classNameGradeIdMap,
                         List<Integer> errorLine,
                         List<String> errorMessages);

    /**
     * 获取策略对应的身份类型
     * @return 身份类型编码
     */
    int getIdentityType();
}
