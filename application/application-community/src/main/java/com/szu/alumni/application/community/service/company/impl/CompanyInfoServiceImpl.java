package com.szu.alumni.application.community.service.company.impl;

import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.component.common.dto.company.request.CompanyInfoPageRequest;
import com.szu.alumni.component.common.dto.company.request.CreateCompanyInfoRequest;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.application.community.service.company.CompanyInfoService;
import com.szu.alumni.component.common.entity.company.CompanyInfoEntity;
import com.szu.alumni.component.repository.dao.company.CompanyInfoDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:01
 */
@Service
@RequiredArgsConstructor
public class CompanyInfoServiceImpl implements CompanyInfoService {

    private final CompanyInfoDao companyInfoDao;
    @Override
    public PageResult<String> searchCompanyName(CompanyInfoPageRequest request) {
        String key = request.getKey();
        if (key == null || key.isEmpty()) {
            return new PageResult<>();
        }
        // 判断是否包含中文字符
        boolean hasChinese = key.matches(".*[\u4e00-\u9fa5]+.*");
        // 判断是否包含英文字母
        boolean hasEnglish = key.matches(".*[a-zA-Z]+.*");

        Page<CompanyInfoEntity> page = new Page<>(request.getCurrent(), request.getSize());
        if (hasChinese) {
            // 处理中文搜索逻辑
            page = companyInfoDao.listByName(key, page);
        } else if (hasEnglish) {
            // 处理英文搜索逻辑
            page = companyInfoDao.listByPinyin(key, page);
        }
        List<String> list = page.getRecords().stream().map(CompanyInfoEntity::getName).toList();
        return new PageResult<>(list, page.getTotal(), request.getCurrent(), request.getSize(), page.getPages());
    }

    /**
     * 创建公司信息 名字唯一
     * 有直接返回  true
     * 无则创建
     * @param request 公司信息
     * @return 创建结果
     */
    @Override
    public Boolean addCompanyInfo(CreateCompanyInfoRequest request) {
        CompanyInfoEntity info = companyInfoDao.getByName(request.getName());
        if (info != null) {
            return true;
        }
        info  = CompanyInfoEntity.builder()
                .name(request.getName())
                .namePy(PinyinUtil.getFirstLetter(request.getName(), "")).build();
        return companyInfoDao.save(info);
    }
}
