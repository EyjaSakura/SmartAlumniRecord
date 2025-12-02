package com.szu.alumni.application.manager.service.team.impl;


import com.szu.alumni.application.manager.service.team.AlumniService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.alumni.request.AlumniExcelRequest;
import com.szu.alumni.component.common.dto.alumni.response.AlumniExcelResponse;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.alumni.AlumniDao;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.component.repository.dao.college.CollegeDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 18:52
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlumniServiceImpl implements AlumniService {

    private final CollegeDao collegeDao;
    private final ClassDao classDao;
    private final AlumniDao alumniDao;

    /**
     * 批量导入校友信息
     * 从Excel文件批量导入校友档案数据
     *
     * @param alumniList 校友信息列表
     * @return 错误信息列表
     */
    @Override
    @Log(module = "校友管理", action = "批量导入", description = "批量导入校友信息")
    public AlumniExcelResponse batchAddAlumni(List<AlumniExcelRequest> alumniList) {

        // 获取所有启用的学院信息
        List<CollegeEntity> collegeEntities = collegeDao.listEnabledColleges();

        // 获取所有启用的班级信息
        List<ClassEntity> classEntities = classDao.listEnabledClass();

        // 构建学院(名称 - id) 映射，用于快速查找
        Map<String, Long> collegeNameIdMap = collegeEntities.stream()
                .filter(entity -> entity.getCollegeName() != null)
                .collect(Collectors.toMap(CollegeEntity::getCollegeName, CollegeEntity::getId));

        // 构建班级(名称 + 年级 - id) 映射，用于快速查找
        Map<String, Long> classNameGradeIdMap = classEntities.stream()
                .filter(entity -> entity.getClassName() != null && entity.getGrade() != null)
                .collect(Collectors.toMap(
                        entity -> entity.getClassName() + entity.getGrade(),
                        ClassEntity::getId));
        // 分离合法和非法数据
        List<Integer> errorLine = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        // 校验每个校友数据的学院信息 分离合法和非法数据
        for (AlumniExcelRequest alumni : alumniList) {
            AlumniEntity existAlumni = alumniDao.selectOneByNumber(alumni.getNumber());
            if (existAlumni != null) {
                errorLine.add(alumni.getLineNumber());
                errorMessages.add("行号:" + alumni.getLineNumber() + "学号 " + alumni.getNumber() + "档案信息已存在");
                continue;
            }
            String collegeName = alumni.getCollegeName();
            Long collegeId = collegeNameIdMap.get(collegeName);
            String classKey = alumni.getClassName() + alumni.getGrade();
            Long classId = classNameGradeIdMap.get(classKey);
            if (collegeId == null) {
                errorLine.add(alumni.getLineNumber());
                errorMessages.add("行号:" + alumni.getLineNumber() + "学院名称 " + collegeName + " 不存在");
            } else if (classId == null) {
                errorLine.add(alumni.getLineNumber());
                errorMessages.add("行号:" + alumni.getLineNumber() + "班级名称 " + classKey + " 不存在");
            } else {
                // 转换为 AlumniEntity
                AlumniEntity alumniEntity = AlumniEntity.builder()
                        .name(alumni.getName())
                        .number(alumni.getNumber())
                        .identity(Integer.valueOf(alumni.getIdentity()))
                        .grade(alumni.getGrade())
                        .collegeId(collegeId)
                        .classId(classId)
                        .major(alumni.getMajor())
                        .status(StatusEnum.ENABLE.getCode()) // 默认未认证状态
                        .build();
                alumniDao.save(alumniEntity);
            }
        }
        return AlumniExcelResponse.builder()
                .hasError(!errorLine.isEmpty())
                .errorLine(errorLine)
                .errorMessages(errorMessages)
                .build();
    }
}
