package com.szu.alumni.component.repository.dao.file;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.file.FileEntity;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/21 16:50
 */
public interface FileDao extends IService<FileEntity> {

    /**
     * 根据文件key查询文件
     *
     * @param fileKey 文件key
     * @return 文件实体
     */
    FileEntity getByFileKey(String fileKey);

}
