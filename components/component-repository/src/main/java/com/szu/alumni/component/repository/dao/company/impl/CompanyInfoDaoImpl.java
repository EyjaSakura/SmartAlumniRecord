package com.szu.alumni.component.repository.dao.company.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.company.CompanyInfoEntity;
import com.szu.alumni.component.repository.dao.company.CompanyInfoDao;
import com.szu.alumni.component.repository.mapper.CompanyInfoMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:10
 */
@Service
public class CompanyInfoDaoImpl extends ServiceImpl<CompanyInfoMapper, CompanyInfoEntity> implements CompanyInfoDao {
    /**
     * 名字查询
     * 获取公司
     *
     * @param name
     */
    @Override
    public CompanyInfoEntity getByName(String name) {
        return lambdaQuery()
                .select(CompanyInfoEntity::getId, CompanyInfoEntity::getName)
                .eq(CompanyInfoEntity::getName, name)
                .one();
    }

    /**
     * 名字查询 中文
     * 获取公司
     *
     * @param name
     */
    @Override
    public Page<CompanyInfoEntity> listByName(String name,Page<CompanyInfoEntity> page) {
        return lambdaQuery()
                .select(CompanyInfoEntity::getId, CompanyInfoEntity::getName)
                .like(CompanyInfoEntity::getName, name)
                .page(page);
    }

    /**
     * 拼音查询
     * 获取公司
     *
     * @param pinyin
     */
    @Override
    public Page<CompanyInfoEntity> listByPinyin(String pinyin,Page<CompanyInfoEntity> page) {
        return lambdaQuery()
                .select(CompanyInfoEntity::getId, CompanyInfoEntity::getName, CompanyInfoEntity::getNamePy)
                .like(CompanyInfoEntity::getNamePy, pinyin)
                .page(page);
    }
}
