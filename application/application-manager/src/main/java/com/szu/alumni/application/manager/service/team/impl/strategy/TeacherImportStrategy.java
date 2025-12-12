package com.szu.alumni.application.manager.service.team.impl.strategy;

import com.szu.alumni.component.common.constant.AlumniIdentity;
import com.szu.alumni.component.common.constant.AlumniStatus;
import com.szu.alumni.component.common.dto.alumni.request.AlumniExcelRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 12:58
 */
@Service
public class TeacherImportStrategy implements AlumniImportStrategy{
    /**
     * 处理校友导入
     *
     * @param alumni              校友信息
     * @param collegeNameIdMap    学院映射
     * @param classNameGradeIdMap 班级映射
     * @param errorLine           错误行号列表
     * @param errorMessages       错误信息列表
     */
    @Override
    public AlumniEntity process(AlumniExcelRequest alumni, Map<String, Long> collegeNameIdMap, Map<String, Long> classNameGradeIdMap, List<Integer> errorLine, List<String> errorMessages) {
        String collegeName = alumni.getCollegeName();
        Long collegeId = collegeNameIdMap.get(collegeName);

        if (collegeId == null) {
            errorLine.add(alumni.getLineNumber());
            errorMessages.add("行号:" + alumni.getLineNumber() + "学院名称 " + collegeName + " 不存在");
            return null;
        }

        // 保存教师信息（无需班级信息 专业信息）
        return AlumniEntity.builder()
                .name(alumni.getName())
                .number(alumni.getNumber())
                .identity(Integer.valueOf(alumni.getIdentity()))
                .grade(alumni.getGrade())
                .alumniType(Integer.valueOf(alumni.getAlumniType()))
                .collegeId(collegeId)
                .status(AlumniStatus.NOT_VERIFIED.getCode())
                .build();
    }

    /**
     * 获取策略对应的身份类型
     *
     * @return 身份类型编码
     */
    @Override
    public int getIdentityType() {
        return AlumniIdentity.TEACHER.getValue();
    }
}
