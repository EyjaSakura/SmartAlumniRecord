package com.szu.alumni.component.repository.dao.company;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.company.CompanyInfoEntity;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:09
 */
public interface CompanyInfoDao extends IService<CompanyInfoEntity> {

    /**
     * 名字查询
     * 获取公司
     */
    CompanyInfoEntity getByName(String name);

    /**
     * 名字查询 中文
     * 获取公司
     */
    Page<CompanyInfoEntity> listByName(String name, Page<CompanyInfoEntity> page);

    /**
     * 拼音查询
     * 获取公司
     */
    Page<CompanyInfoEntity> listByPinyin(String pinyin, Page<CompanyInfoEntity> page);
}
