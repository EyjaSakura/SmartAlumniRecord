package com.szu.alumni.application.manager.service.team.impl;

import cn.hutool.core.util.StrUtil;
import com.szu.alumni.application.manager.service.team.AlumniService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.user.request.AlumniExcelRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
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
import java.util.Objects;
import java.util.Set;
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
    public List<String> batchAddAlumni(List<AlumniExcelRequest> alumniList) {

        // 获取所有启用的学院信息
        List<CollegeEntity> collegeEntities = collegeDao.listEnabledColleges();

        // 构建学院名称集合，用于快速查找
        Set<String> validCollegeCodes = collegeEntities.stream()
                .map(CollegeEntity::getCollegeName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        // 分离合法和非法数据
        List<String> errorMessages = new ArrayList<>();

        // 校验每个校友数据的学院信息 分离合法和非法数据
        for (AlumniExcelRequest alumni : alumniList) {

            String collegeName = alumni.getCollegeName();

            if (StrUtil.isNotBlank(collegeName) && !validCollegeCodes.contains(collegeName)) {
                errorMessages.add("行号:" + alumni.getLineNumber() + "学院名称 " + collegeName + " 不存在");
            } else {
                // 转换为 AlumniEntity
                AlumniEntity alumniEntity = AlumniEntity.builder()
                        .name(alumni.getName())
                        .number(alumni.getNumber())
                        .identity(Integer.valueOf(alumni.getIdentity()))
                        .enrollmentYear(alumni.getEnrollmentYear())
                        .collegeName(collegeName)
                        .major(alumni.getMajor())
                        .className(alumni.getClassName())
                        .status(StatusEnum.ENABLE.getCode()) // 默认未认证状态
                        .build();
                alumniDao.save(alumniEntity);
            }
        }
        return errorMessages;
    }
}
