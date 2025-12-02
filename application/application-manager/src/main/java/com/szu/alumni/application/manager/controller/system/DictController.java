package com.szu.alumni.application.manager.controller.system;

import com.szu.alumni.application.manager.service.system.DictService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.dict.request.*;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.dict.DictEntity;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:19
 */
@Slf4j
@RestController
@RequestMapping("/manager/dict")
@RequiredArgsConstructor
@Tag(name = "字典管理", description = "字典管理相关接口")
public class DictController {

    private final DictService dictService;

    /**
     * 通过ID查询字典信息
     * @param id 字典ID
     * @return 包含字典信息的响应对象
     */
    @GetMapping("/details/{id}")
    @Operation(summary = "通过ID查询字典信息", description = "通过ID查询字典信息")
    public Result<DictEntity> getDictById(@PathVariable Long id) {
        return Result.success(dictService.getDictById(id));
    }

    /**
     * 通过dictType查重字典
     * @param dictType 字典类型
     * @return 查重结果
     */
    @GetMapping("/check")
    @Operation(summary = "通过dictType查重字典", description = "通过dictType查重字典")
    public Result<Boolean> checkDictByDictType(@RequestParam String dictType) {
        return Result.success(dictService.checkDictByDictType(dictType));
    }

    /**
     * 分页查询字典信息
     * query 可根据字典名称描述 字典类型 来查询
     * @param request 查询参数
     * @return 包含分页结果的响应对象
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询字典信息", description = "分页查询字典信息")
    public Result<PageResult<DictEntity>> getDictPage(@RequestBody DictPagesRequest request) {
        return Result.success(dictService.getDictPage(request));
    }

    /**
     * 添加字典
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "添加字典", description = "添加字典信息")
    @RequirePermission("dict:add")
    public Result<Boolean> saveDict(@Valid @RequestBody CreateDictRequest createDictRequest) {
        return Result.status(dictService.saveDict(createDictRequest));
    }

    /**
     * 删除字典
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除字典", description = "删除字典")
    @RequirePermission("dict:delete")
    public Result<Boolean> removeDictById(@PathVariable Long id) {
        return Result.status(dictService.removeDictById(id));
    }

    /**
     * 修改字典信息
     *
     * @return 操作结果 success/false
     */
    @PutMapping
    @Operation(summary = "修改字典信息", description = "修改字典信息")
    @RequirePermission("dict:update")
    public Result<Boolean> updateDict(@Valid @RequestBody UpdateDictRequest updateDictRequest) {
        return Result.status(dictService.updateDict(updateDictRequest));
    }


    /**
     * 分页查询字典项
     * @return 分页查询结果
     */
    @PostMapping("/item/page")
    @Operation(summary = "分页查询字典项", description = "分页查询字典项")
    public Result<PageResult<DictItemEntity>> getDictItemPage(@RequestBody DictItemPagesRequest request) {
        return Result.success(dictService.getDictItemPage(request));

    }

    /**
     * 通过id查询字典项详情
     * @param id 字典项id
     * @return 包含字典项详情的响应结果
     */
    @GetMapping("/item/details/{id}")
    @Operation(summary = "通过id查询字典项详情", description = "通过id查询字典项详情")
    public Result<DictItemEntity> getDictItemById(@PathVariable("id") Long id) {
        return Result.success(dictService.getDictItemById(id));
    }

    /**
     * 通过dictType 和 label查重字典项
     * @param dictType 字典类型
     * @param label 字典项名称
     * @return 查重结果
     */
    @GetMapping("/item/check")
    @Operation(summary = "通过dictType 和 label查重字典项", description = "通过dictType 和 label查重字典项")
    public Result<Boolean> checkDictItem(@RequestParam String dictType, @RequestParam String label) {
        return Result.success(dictService.checkDictItem(dictType, label));
    }


    /**
     * 新增字典项
     * dictId 必须
     * @return 操作结果
     */
    @PostMapping("/item")
    @Operation(summary = "新增字典项", description = "新增字典项")
    @RequirePermission("dict:item_add")
    public Result<Boolean> saveDictItem(@RequestBody CreateDictItemRequest request) {
        return Result.status(dictService.saveDictItem(request));
    }

    /**
     * 修改字典项
     * 修改的是字典项信息 关联字典id不允许修改
     * @return 操作结果
     */
    @PutMapping("/item")
    @Operation(summary = "修改字典项", description = "修改字典项")
    @RequirePermission("dict:item_update")
    public Result<Boolean> updateDictItem(@RequestBody UpdateDictItemRequest request) {
        return Result.status(dictService.updateDictItem(request));
    }

    /**
     * 通过id删除字典项
     * @param id 字典项id
     * @return 操作结果
     */
    @DeleteMapping("/item/{id}")
    @Operation(summary = "通过id删除字典项", description = "通过id删除字典项")
    @RequirePermission("dict:item_delete")
    public Result<Boolean> removeDictItemById(@PathVariable Long id) {
        return Result.status(dictService.removeDictItemById(id));
    }

    /**
     * 通过字典类型查找字典项
     * @param dictType 类型
     * @return 同类型字典
     */
    @GetMapping("/type/{dictType}")
    @Operation(summary = "通过字典类型查找字典", description = "通过字典类型查找字典")
    public Result<List<DictItemEntity>> getDictByDictType(@PathVariable String dictType) {
        return Result.success(dictService.getDictItemByDictType(dictType));
    }


}
