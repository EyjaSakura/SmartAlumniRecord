package com.szu.alumni.application.manager.controller.team;

import com.szu.alumni.application.manager.service.team.ClassService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.framework.base.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 班级相关信息 班级控制器
 * 通过管理员id筛选访问强关联
 */
@Slf4j
@RestController
@RequestMapping("/manager/class")
@RequiredArgsConstructor
@RequirePermission("class")
public class ClassController {

    private final ClassService classService;

    /**
     * 获取班级分页 通过管理员id进行数据范围筛选
     * @param request 分页查询请求
     * @return 分页结果
     */
    @PostMapping("/pages")
    @RequirePermission("class:page")
    public Result<PageResult<ClassEntity>> getClassPages(@RequestBody ClassPagesRequest request) {
        return Result.success(classService.getClassPages(request));
    }

    /**
     * 添加班级
     * @param classEntity 新增的班级
     * @return 是否成功
     */
    @PostMapping("")
    @RequirePermission("class:create")
    public Result<Boolean> addClass(@RequestBody ClassEntity classEntity) {
        return Result.success(classService.addClass(classEntity));
    }

    /**
     * 删除班级
     * @param id 班级ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    @RequirePermission("class:delete")
    public Result<Boolean> deleteClass(@PathVariable Long id) {
        return classService.deleteClass(id)?Result.success(true):Result.fail();
    }

    /**
     * 更新班级
     * @param classEntity 更新的班级
     * @return 是否成功
     */
    @PutMapping("")
    @RequirePermission("class:update")
    public Result<Boolean> updateClass(@RequestBody ClassEntity classEntity) {
        return classService.updateClass(classEntity)?Result.success(true):Result.fail();
    }
}
