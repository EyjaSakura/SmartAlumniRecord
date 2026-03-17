package com.szu.alumni.application.manager.controller.team;

import com.szu.alumni.application.manager.service.team.AlumniService;
import com.szu.alumni.application.manager.service.team.UserAlumniService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.alumni.request.*;
import com.szu.alumni.component.common.dto.alumni.response.AlumniExcelResponse;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.user.request.BindUserAlumniRequest;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.excel.annotation.RequestExcel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 校友档案信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/manager/alumni")
@RequiredArgsConstructor
@RequirePermission("alumni")
public class AlumniController {

    private final AlumniService alumniService;
    private final UserAlumniService userAlumniService;

    /**
     * 管理端 分页查询校友信息
     * @param request
     * @return
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询校友信息")
    public Result<PageResult<AlumniPageResponse>> getAlumniPage(@RequestBody AlumniPageRequest request){
        return Result.success(alumniService.getAlumniPage(request));
    }

    /**
     * 管理端 批量上传校友信息
     * @param alumniList 校友信息 excel导入
     * @return 错误信息
     */
    @PostMapping("/batch")
    @Operation(summary = "批量导入校友信息")
    @RequirePermission("alumni:batch")
    public Result<AlumniExcelResponse> batchAddAlumni(@RequestExcel List<AlumniExcelRequest> alumniList) {
        AlumniExcelResponse alumniExcelResponse = alumniService.batchAddAlumni(alumniList);
        return Result.success(alumniExcelResponse);
    }

    /**
     * 管理端 批量导入简略版校友信息
     * 只包含姓名、学号、专业，年份从学号前四位自动提取
     * @param alumniList 简略版校友信息列表
     * @return 错误信息
     */
    @PostMapping("/batch/simple-student")
    @Operation(summary = "批量导入简略学生校友信息", description = "只包含姓名、学号、专业，年份从学号前四位自动提取，身份默认学生")
    @RequirePermission("alumni:batch")
    public Result<AlumniExcelResponse> batchAddSimpleStudent(@RequestExcel List<SimpleAlumniExcelRequest> alumniList) {
        AlumniExcelResponse response = alumniService.batchAddSimpleStudent(alumniList);
        return Result.success(response);
    }



    /**
     * 管理端 添加校友信息
     * @param request 新增的校友信息
     * @return 是否成功
     */
    @PostMapping("")
    @Operation(summary = "添加校友信息")
    @RequirePermission("alumni:add")
    public Result<Boolean> addAlumni(@RequestBody CreateAlumniRequest request) {
        return Result.status(alumniService.addAlumni(request));
    }

    /**
     * 管理端 删除校友信息
     * @param id 删除的校友信息 id
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除校友信息")
    @RequirePermission("alumni:delete")
    public Result<Boolean> deleteAlumniById(@PathVariable @Schema(description = "校友信息 id") Long id) {
        return Result.status(alumniService.deleteAlumniById(id));
    }

    /**
     * 管理端 修改校友信息
     * @param request 修改的校友信息
     * @return 是否成功
     */
    @PutMapping("")
    @Operation(summary = "修改校友信息")
    @RequirePermission("alumni:update")
    public Result<Boolean> updateAlumniById(@RequestBody UpdateAlumniRequest request) {
        return Result.status(alumniService.updateAlumniById(request));
    }

    /**
     * 根据姓名查询校友信息
     * @param name  姓名
     * @return 校友信息
     */
    @GetMapping("/name")
    public Result<List<AlumniPageResponse>> getAlumniByName(@RequestParam @Schema(description = "姓名") String name) {
        return Result.success(alumniService.getAlumniByName(name));
    }

    /**
     * 绑定校友信息
     * @param request 请求
     * @return 是否成功
     */
    @PostMapping("/bind/alumni")
    @Operation(summary = "绑定校友信息", description = "绑定校友信息 简单实现")
    public Result<Boolean> bindAlumni(@RequestBody BindUserAlumniRequest request){
        return Result.success(userAlumniService.bindAlumni(request));
    }

    /**
     *  根据id列表查询校友信息
     * @param ids id列表
     * @return  校友信息
     */
    @PostMapping("/list")
    public Result<List<AlumniPageResponse>> getAlumniListByIds(@RequestBody List<Long> ids) {
        return Result.success(alumniService.getAlumniListByIds(ids));
    }


}
