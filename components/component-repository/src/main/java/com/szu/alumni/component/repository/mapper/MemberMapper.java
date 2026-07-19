package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.member.MemberEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员Mapper接口
 * 提供会员数据的数据库操作
 */
@Mapper
public interface MemberMapper extends BaseMapper<MemberEntity> {

}