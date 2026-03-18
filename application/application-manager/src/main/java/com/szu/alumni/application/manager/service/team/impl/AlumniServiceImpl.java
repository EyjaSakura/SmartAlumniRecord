package com.szu.alumni.application.manager.service.team.impl;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.team.AlumniService;
import com.szu.alumni.application.manager.service.team.UserAlumniService;
import com.szu.alumni.application.manager.service.team.impl.strategy.AlumniImportStrategy;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.constant.AlumniIdentity;
import com.szu.alumni.component.common.constant.AlumniStatus;
import com.szu.alumni.component.common.constant.AlumniType;
import com.szu.alumni.component.common.dto.alumni.request.*;
import com.szu.alumni.component.common.dto.alumni.response.AlumniExcelResponse;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.component.repository.dao.alumni.AlumniDao;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.component.repository.dao.college.CollegeDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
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
    private final UserAlumniService userAlumniService;
    // 注入所有策略实现
    private final List<AlumniImportStrategy> strategies;

    // 策略映射缓存
    private Map<Integer, AlumniImportStrategy> strategyMap;

    @PostConstruct
    public void initStrategyMap() {
        strategyMap = strategies.stream()
                .collect(Collectors.toMap(AlumniImportStrategy::getIdentityType, Function.identity()));
    }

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
            AlumniEntity alumniEntity = processAlumni(alumni, collegeNameIdMap, classNameGradeIdMap, errorLine, errorMessages);
            if(alumniEntity != null)
                alumniDao.save(alumniEntity);
        }
        return AlumniExcelResponse.builder()
                .hasError(!errorLine.isEmpty())
                .errorLine(errorLine)
                .errorMessages(errorMessages)
                .build();
    }

    /**
     * 处理校友数据
     */
    private AlumniEntity processAlumni(AlumniExcelRequest alumni,
                                       Map<String, Long> collegeNameIdMap,
                                       Map<String, Long> classNameGradeIdMap,
                                       List<Integer> errorLine,
                                       List<String> errorMessages){
        // 检查学号是否已存在
        AlumniEntity existAlumni = alumniDao.selectOneByNumber(alumni.getNumber());
        if (existAlumni != null) {
            errorLine.add(alumni.getLineNumber());
            errorMessages.add("行号:" + alumni.getLineNumber() + "学号/工号 " + alumni.getNumber() + "档案信息已存在");
            return null;
        }

        // 根据身份类型选择相应策略
        int identity = Integer.parseInt(alumni.getIdentity());
        AlumniImportStrategy strategy = strategyMap.get(identity);

        if (strategy != null) {
            return strategy.process(alumni, collegeNameIdMap, classNameGradeIdMap, errorLine, errorMessages);
        } else {
            errorLine.add(alumni.getLineNumber());
            errorMessages.add("行号:" + alumni.getLineNumber() + "不支持的身份类型: " + identity);
        }
        return null;
    }

    /**
     * 添加校友信息
     * @param request 创建校友信息
     * @return 添加成功
     */
    @Override
    @Log(module = "校友管理", action = "添加", description = "添加校友信息")
    public boolean addAlumni(CreateAlumniRequest request) {
        AlumniEntity alumniEntity = alumniDao.selectOneByNumber(request.getNumber());
        AssertUtil.isNull(alumniEntity, "学号 " + request.getNumber() + "档案信息已存在");
        AlumniEntity entity = AlumniEntity.builder()
                .name(request.getName())
                .number(request.getNumber())
                .identity(request.getIdentity())
                .grade(request.getGrade())
                .alumniType(request.getAlumniType())
                .collegeId(request.getCollegeId())
                .classId(request.getClassId())
                .major(request.getMajor())
                .status(AlumniStatus.NOT_VERIFIED.getCode())
                .build();
        return alumniDao.save(entity);
    }

    /**
     * 获取校友信息分页
     * @param request 分页参数
     * @return 分页结果
     */
    @Override
    public PageResult<AlumniPageResponse> getAlumniPage(AlumniPageRequest request) {
        Page<AlumniEntity> alumniPage = alumniDao.getAlumniPage(request);
        List<AlumniPageResponse> alumniPageResponses = buildAlumniPageResponseList(alumniPage.getRecords());
        return new PageResult<>(alumniPageResponses, alumniPage.getTotal(), request.getCurrent(), request.getSize(), alumniPage.getPages());
    }

    /**
     * 通过姓名获取校友信息
     * @param name 名称
     * @return 校友信息列表
     */
    @Override
    public List<AlumniPageResponse> getAlumniByName(String name) {
        List<AlumniEntity> alumniEntities = alumniDao.getAlumniByName(name);
        if (alumniEntities == null || alumniEntities.isEmpty()) {
            return Collections.emptyList();
        }
        return buildAlumniPageResponseList(alumniEntities);
    }

    /**
     * 通过id列表获取校友信息列表
     * @param ids id列表
     * @return 校友信息列表
     */
    @Override
    public List<AlumniPageResponse> getAlumniListByIds(List<Long> ids) {
        List<AlumniEntity> alumniEntities = alumniDao.getAlumniListByIds(ids);
        return buildAlumniPageResponseList(alumniEntities);
    }

    /**
     * 删除校友信息
     * @param id  id
     * @return 删除成功
     */
    @Override
    @Log(module = "校友管理", action = "删除", description = "删除校友信息")
    public boolean deleteAlumniById(Long id) {
        List<UserAlumniEntity> userAlumni = userAlumniService.getUserAlumni(id);
        AssertUtil.isTrue(userAlumni.isEmpty(), "校友信息已绑定用户，请先解绑用户");
        return alumniDao.removeById(id);
    }

    /**
     * 更新校友信息
     * @param request 更新校友信息
     * @return 更新成功
     */
    @Override
    @Log(module = "校友管理", action = "更新", description = "更新校友信息")
    public boolean updateAlumniById(UpdateAlumniRequest request) {
        AlumniEntity alumni = alumniDao.getById(request.getId());
        AssertUtil.notNull(alumni, "校友信息不存在");
        alumni = AlumniEntity.builder()
                .name(request.getName())
                .number(request.getNumber())
                .identity(request.getIdentity())
                .grade(request.getGrade())
                .alumniType(request.getAlumniType())
                .collegeId(request.getCollegeId())
                .classId(request.getClassId())
                .major(request.getMajor())
                .build();
        alumni.setId(request.getId());
        return alumniDao.updateById(alumni);
    }
    /**
     * 批量导入简略版学生校友信息信息
     * 只包含姓名、学号、专业，年份从学号前四位提取
     *
     * @param alumniList 简略版学生校友信息列表
     * @return 错误信息
     */
    @Override
    public AlumniExcelResponse batchAddSimpleStudent(List<SimpleAlumniExcelRequest> alumniList) {
        List<Integer> errorLine = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        for (int i = 0; i < alumniList.size(); i++) {
            SimpleAlumniExcelRequest request = alumniList.get(i);
            int lineNumber = i + 1;

            try {
                // 检查学号是否已存在
                AlumniEntity existAlumni = alumniDao.selectOneByNumber(request.getNumber());
                if (existAlumni != null) {
                    errorLine.add(lineNumber);
                    errorMessages.add("行号:" + lineNumber + " 学号 " + request.getNumber() + " 档案信息已存在");
                    continue;
                }

                // 从学号前四位提取年份
                Integer grade = extractGradeFromNumber(request.getNumber());

                // 构建校友实体，默认设置：身份=1(学生), 学历=0(未知), 状态=1(未认证)
                AlumniEntity entity = AlumniEntity.builder()
                        .name(request.getName())
                        .number(request.getNumber())
                        .identity(AlumniIdentity.STUDENT.getValue())  // 默认学生
                        .grade(grade)
                        .alumniType(AlumniType.UNDERGRADUATE.getCode())  // 默认本科
                        .major(request.getMajor())
                        .status(AlumniStatus.NOT_VERIFIED.getCode())
                        .build();

                alumniDao.save(entity);

            } catch (Exception e) {
                errorLine.add(lineNumber);
                errorMessages.add("行号:" + lineNumber + " 处理失败：" + e.getMessage());
                log.error("导入简略版校友信息失败，行号：{}, 错误：{}", lineNumber, e.getMessage(), e);
            }
        }

        return AlumniExcelResponse.builder()
                .hasError(!errorLine.isEmpty())
                .errorLine(errorLine)
                .errorMessages(errorMessages)
                .build();
    }
    /**
     * 从学号前四位提取年份
     * @param number 学号
     * @return 年份
     */
    private Integer extractGradeFromNumber(String number) {
        if (number == null || number.length() < 4) {
            return null;
        }
        try {
            return Integer.parseInt(number.substring(0, 4));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 通过实体 构建校友信息相应列表
     * @param alumniEntities 校友信息实体列表
     * @return 校友信息相应列表
     */
    public List<AlumniPageResponse> buildAlumniPageResponseList(List<AlumniEntity> alumniEntities) {
        //获取待查询的学院id
        List<Long> collegeIds = alumniEntities.stream().map(AlumniEntity::getCollegeId).distinct().toList();
        List<CollegeEntity> collegeEntities = collegeDao.getCollegeListByIds(collegeIds);
        Map<Long, CollegeEntity> collegeNameIdMap = collegeEntities.stream().collect(Collectors.toMap(CollegeEntity::getId, collegeEntity -> collegeEntity));

        //获取待查询的学班级id
        List<Long> classIds = alumniEntities.stream().map(AlumniEntity::getClassId).distinct().toList();
        List<ClassEntity> classEntities = classDao.getClassListByIds(classIds);
        Map<Long, ClassEntity> classNameGradeIdMap = classEntities.stream().collect(Collectors.toMap(ClassEntity::getId, classEntity -> classEntity));

        return alumniEntities.stream().map(entity -> {
            CollegeEntity collegeEntity = entity.getCollegeId() != null ? collegeNameIdMap.get(entity.getCollegeId()) : null;
            ClassEntity classEntity = entity.getClassId() != null ? classNameGradeIdMap.get(entity.getClassId()) : null;

            return AlumniPageResponse.builder()
                    .id(entity.getId())
                    .name(entity.getName())
                    .number(entity.getNumber())
                    .identity(entity.getIdentity())
                    .grade(entity.getGrade())
                    .alumniType(entity.getAlumniType())
                    .collegeName(collegeEntity != null ? collegeEntity.getCollegeName() : null)
                    .collegeId(entity.getCollegeId())
                    .className(classEntity != null ? classEntity.getClassName() : null)
                    .classId(entity.getClassId())
                    .major(entity.getMajor())
                    .status(entity.getStatus())
                    .build();
        }).toList();
    }
}
