package com.szu.alumni.application.manager.service.team.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.system.AdminUserService;
import com.szu.alumni.application.manager.service.team.CollegeService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.college.request.CollegePagesRequest;
import com.szu.alumni.component.common.dto.college.request.CreateCollegeRequest;
import com.szu.alumni.component.common.dto.college.response.CollegeDictResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.feign.client.auth.UserClient;
import com.szu.alumni.component.repository.dao.college.CollegeDao;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final AdminUserService adminUserService;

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
     * @param request 学院
     * @return 是否成功
     */
    @Override
    @Log(module = "学院管理", action = "添加", description = "添加学院：#{#request.collegeName}")
    @Transactional(rollbackFor = Exception.class)
    public Boolean addCollege(CreateCollegeRequest request) {
        CollegeEntity oneByCollegeName = collegeDao.getOneByCollegeName(request.getCollegeName());
        AssertUtil.isNull(oneByCollegeName, "学院已存在");
        // 构造学院
        CollegeEntity college = CollegeEntity.builder()
                .collegeName(request.getCollegeName())
                .description(request.getDescription())
                .logo(request.getLogo())
                .contactPhone(request.getContactPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .url(request.getUrl())
                .adminAccount(request.getAdminAccount())
                .sortOrder(request.getSortOrder())
                .status(request.getStatus()).build();
        boolean collegeSave = collegeDao.save(college);
        AssertUtil.isTrue(collegeSave, "添加学院失败");
        // 创建管理员账号 调用 管理员管理服务
        CreateCollegeAdminRequest collegeAdminRequest = CreateCollegeAdminRequest.builder()
                .username(request.getAdminAccount())
                .nickname(request.getCollegeName() + "管理员")
                .collegeId(college.getId())
                .build();
        Boolean collegeAdminResponse = adminUserService.createCollegeAdmin(collegeAdminRequest);
        AssertUtil.isTrue(collegeAdminResponse, "添加学院管理员失败");
        return true;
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
