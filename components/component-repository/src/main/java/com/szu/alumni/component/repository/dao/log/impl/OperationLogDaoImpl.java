package com.szu.alumni.component.repository.dao.log.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.repository.dao.log.OperationLogDao;
import com.szu.alumni.component.repository.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

/**
 * 操作日志Dao实现类
 *
 * @author SmartAlumniRecord
 */
@Service
public class OperationLogDaoImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity> implements OperationLogDao {
}

