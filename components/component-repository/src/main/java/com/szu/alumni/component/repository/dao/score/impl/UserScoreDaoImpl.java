package com.szu.alumni.component.repository.dao.score.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;
import com.szu.alumni.component.repository.dao.score.UserScoreDao;
import com.szu.alumni.component.repository.mapper.UserScoreMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户积分表的数据库访问接口实现
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserScoreDaoImpl extends ServiceImpl<UserScoreMapper, UserScoreEntity> implements UserScoreDao {

}
