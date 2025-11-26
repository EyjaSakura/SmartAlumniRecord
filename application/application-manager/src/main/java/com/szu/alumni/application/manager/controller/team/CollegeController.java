package com.szu.alumni.application.manager.controller.team;

import com.szu.alumni.application.manager.service.team.CollegeService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.college.request.CollegePagesRequest;
import com.szu.alumni.component.common.dto.college.request.CreateCollegeRequest;
import com.szu.alumni.component.common.dto.college.response.CollegeDictResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.framework.base.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 学院信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/manager/college")
@RequiredArgsConstructor
@RequirePermission("college")
public class CollegeController {

    private final CollegeService collegeService;

    /**
     * 获取学院分页
     * @param request 分页查询请求
     * @return 分页结果
     */
    @PostMapping("/pages")
    @RequirePermission("college:page")
    public Result<PageResult<CollegeEntity>> getCollegePages(@RequestBody CollegePagesRequest request) {
        return Result.success(collegeService.getCollegePages(request));
    }

    /**
     * 添加学院
     * 创建学院对应管理员账号
     * @param college 新增的学院
     * @return 是否成功
     */
    @PostMapping("")
    @RequirePermission("college:create")
    public Result<Boolean> addCollege(@RequestBody CreateCollegeRequest college) {
        return Result.success(collegeService.addCollege(college));
    }

    /**
     * 删除学院
     * @param id 学院ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    @RequirePermission("college:delete")
    public Result<Boolean> deleteCollege(@PathVariable Long id) {
        return Result.success(collegeService.deleteCollege(id));
    }

    /**
     * 更新学院
     * @param college 更新的学院
     * @return 是否成功
     */
    @PutMapping("")
    @RequirePermission("college:update")
    public Result<Boolean> updateCollege(@RequestBody CollegeEntity college) {
        return Result.success(collegeService.updateCollege(college));
    }

    /**
     * 获取学院字典
     * @return 学院字典
     */
    @GetMapping("/dict")
    public Result<CollegeDictResponse> getCollegeDict() {
        return Result.success(collegeService.getCollegeDict());
    }
}
