package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.member.InviteRecordEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 邀请记录Mapper接口
 * 提供邀请记录数据的数据库操作
 */
@Mapper
public interface InviteRecordMapper extends BaseMapper<InviteRecordEntity> {

}