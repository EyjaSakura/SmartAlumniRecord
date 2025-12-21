package com.szu.alumni.component.repository.dao.file.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.file.FileEntity;
import com.szu.alumni.component.repository.dao.file.FileDao;
import com.szu.alumni.component.repository.mapper.FileMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/21 16:51
 */
@Service
public class FileDaoImpl extends ServiceImpl<FileMapper, FileEntity> implements FileDao {
    /**
     * 根据文件key查询文件
     *
     * @param fileKey 文件key
     * @return 文件实体
     */
    @Override
    public FileEntity getByFileKey(String fileKey) {
        return lambdaQuery().eq(FileEntity::getFileKey, fileKey).one();
    }
}
