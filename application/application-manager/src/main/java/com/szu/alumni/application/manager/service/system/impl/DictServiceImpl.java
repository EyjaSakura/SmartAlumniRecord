package com.szu.alumni.application.manager.service.system.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.system.DictService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.dict.request.*;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.dict.DictEntity;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.szu.alumni.component.repository.dao.dict.DictDao;
import com.szu.alumni.component.repository.dao.dict.DictItemDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private final DictDao dictDao;
    private final DictItemDao dictItemDao;

    /**
     * 根据id获取字典
     * @param id 字典id
     * @return 字典
     */
    @Override
    public DictEntity getDictById(Long id) {
        DictEntity byId = dictDao.getById(id);
        AssertUtil.notNull(byId, ResultCode.NOT_FOUND);
        return byId;
    }

    /**
     * 获取字典分页
     * @param request 字典分页请求
     * @return 字典分页结果
     */
    @Override
    public PageResult<DictEntity> getDictPage(DictPagesRequest request) {
        Page<DictEntity> dictPage = dictDao.getDictPage(request);
        return new PageResult<>(dictPage.getRecords(), dictPage.getTotal(), dictPage.getCurrent(), dictPage.getSize());
    }

    /**
     * 保存字典
     * @param createDictRequest 字典
     * @return 保存结果
     */
    @Override
    @Log(module = "字典管理", action = "保存字典", description = "保存字典")
    public boolean saveDict(CreateDictRequest createDictRequest) {
        AssertUtil.isTrue(!checkDictByDictType(createDictRequest.getDictType()), "字典已存在");
        DictEntity dictEntity = DictEntity.builder()
                .dictType(createDictRequest.getDictType())
                .description(createDictRequest.getDescription())
                .remarks(createDictRequest.getRemarks())
                .build();
        return dictDao.save(dictEntity);
    }

    /**
     * 删除字典
     * @param id 字典id
     * @return 删除结果
     */
    @Override
    @Log(module = "字典管理", action = "删除字典", description = "删除字典")
    public boolean removeDictById(Long id) {
        return dictDao.removeById(id);
    }

    /**
     * 修改字典
     * @param updateDictRequest 字典
     * @return 修改结果
     */
    @Override
    @Log(module = "字典管理", action = "修改字典", description = "修改字典")
    public boolean updateDict(UpdateDictRequest updateDictRequest) {
        DictEntity dictEntity = dictDao.getById(updateDictRequest.getId());
        AssertUtil.notNull(dictEntity, "字典不存在");
        // 更新字典信息
        dictEntity.setDescription(updateDictRequest.getDescription())
                .setRemarks(updateDictRequest.getRemarks());

        return dictDao.updateById(dictEntity);
    }

    /**
     * 获取字典项分页
     * @param request 字典项分页请求
     * @return 字典项分页结果
     */
    @Override
    public PageResult<DictItemEntity> getDictItemPage(DictItemPagesRequest request) {
        Page<DictItemEntity> dictItemPage = dictItemDao.getDictItemPage(request);
        return new PageResult<>(dictItemPage.getRecords(), dictItemPage.getTotal(), dictItemPage.getCurrent(), dictItemPage.getSize());
    }

    /**
     * 根据id获取字典项
     * @param id 字典项id
     * @return 字典项
     */
    @Override
    public DictItemEntity getDictItemById(Long id) {
        DictItemEntity byId = dictItemDao.getById(id);
        AssertUtil.notNull(byId, ResultCode.NOT_FOUND);
        return byId;
    }

    /**
     * 保存字典项
     * @param request 字典项
     * @return 保存结果
     */
    @Override
    @Log(module = "字典管理", action = "保存字典项", description = "保存字典项")
    public boolean saveDictItem(CreateDictItemRequest request) {
        AssertUtil.isTrue(!checkDictItem(request.getDictType(), request.getLabel()), "字典项已存在");
        DictItemEntity dictItemEntity = DictItemEntity.builder()
                .dictId(request.getDictId())
                .itemValue(request.getItemValue())
                .label(request.getLabel())
                .dictType(request.getDictType())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder())
                .build();
        return dictItemDao.save(dictItemEntity);
    }

    /**
     *  修改字典项
     * @param request 字典项更新信息
     * @return 修改结果
     */
    @Override
    @Log(module = "字典管理", action = "修改字典项", description = "修改字典项")
    public boolean updateDictItem(UpdateDictItemRequest request) {
        DictItemEntity dictItemEntity = dictItemDao.getById(request.getId());
        AssertUtil.notNull(dictItemEntity, "字典项不存在");
        dictItemEntity.setItemValue(request.getItemValue())
                .setLabel(request.getLabel())
                .setDescription(request.getDescription())
                .setSortOrder(request.getSortOrder());
        return dictItemDao.updateById(dictItemEntity);
    }

    /**
     * 删除字典项
     * @param id 字典项id
     * @return 删除结果
     */
    @Override
    @Log(module = "字典管理", action = "删除字典项", description = "删除字典项")
    public boolean removeDictItemById(Long id) {
        return dictItemDao.removeById(id);
    }

    /**
     * 根据字典类型获取字典项
     * @param dictType 字典类型
     * @return 字典项
     */
    @Override
    public List<DictItemEntity> getDictItemByDictType(String dictType) {
        return dictItemDao.getDictItemByDictType(dictType);
    }

    @Override
    public Boolean checkDictByDictType(String dictType) {
        DictEntity dictEntity = dictDao.checkDictByDictType(dictType);
        return dictEntity == null;
    }

    @Override
    public Boolean checkDictItem(String dictType, String label) {
        DictItemEntity dictItemEntity = dictItemDao.checkDictItem(dictType, label);
        return dictItemEntity == null;
    }
}
