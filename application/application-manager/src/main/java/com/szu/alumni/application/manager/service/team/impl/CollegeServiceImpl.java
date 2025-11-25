package com.szu.alumni.application.manager.service.team.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.team.CollegeService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.community.request.CollegePagesRequest;
import com.szu.alumni.component.common.dto.community.response.CollegeDictResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.repository.dao.college.CollegeDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 12:55
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollegeServiceImpl implements CollegeService {

    private final CollegeDao collegeDao;

    /**
     * 获取学院分页
     * @param request 请求
     * @return 分页结果
     */
    @Override
    public PageResult<CollegeEntity> getCollegePages(CollegePagesRequest request) {

        Page<CollegeEntity> collegeEntityPage = collegeDao.PageColleges(request);
        return new PageResult<>(collegeEntityPage.getRecords(), collegeEntityPage.getTotal(), collegeEntityPage.getCurrent(), collegeEntityPage.getSize());
    }

    /**
     * 添加学院
     * @param college 学院
     * @return 是否成功
     */
    @Override
    @Log(module = "学院管理", action = "添加", description = "添加学院：#{#college.collegeName}")
    public Boolean addCollege(CollegeEntity college) {
        return collegeDao.save(college);
    }

    /**
     * 删除学院
     * @param id  id
     * @return 是否成功
     */
    @Override
    @Log(module = "学院管理", action = "删除", description = "删除学院：ID=#{#id}")
    public Boolean deleteCollege(Long id) {
        return collegeDao.removeById(id);
    }

    /**
     * 修改学院
     * @param college 学院
     * @return 是否成功
     */
    @Override
    @Log(module = "学院管理", action = "修改", description = "修改学院：#{#college.collegeName}")
    public Boolean updateCollege(CollegeEntity college) {
        return collegeDao.updateById(college);
    }

    @Override
    public CollegeDictResponse getCollegeDict() {
        // 获取学院列表
        List<CollegeEntity> collegeEntities = collegeDao.dictListEnabledColleges();
        // 构造学院字典
        CollegeDictResponse collegeDictResponse = new CollegeDictResponse();
        collegeDictResponse.setCollegeDict(new HashMap<>());
        for (CollegeEntity collegeEntity : collegeEntities){
            collegeDictResponse.getCollegeDict().put(collegeEntity.getId(), collegeEntity.getCollegeName());
        }
        return collegeDictResponse;
    }
}
