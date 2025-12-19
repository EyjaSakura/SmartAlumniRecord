package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.mapper.UserAlumniMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:02
 */
@Service
public class UserAlumniDaoImpl extends ServiceImpl<UserAlumniMapper, UserAlumniEntity> implements UserAlumniDao {
    /**
     * 根据用户ID和校友ID获取用户和校友关系
     * @param userId 用户ID
     * @param alumniId 校友ID
     * @return 用户和校友关系
     */
    @Override
    public UserAlumniEntity getByUserIdAndAlumniId(Long userId, Long alumniId) {
        return lambdaQuery()
                .eq(UserAlumniEntity::getUserId, userId)
                .eq(UserAlumniEntity::getAlumniId, alumniId)
                .one();
    }

    /**
     * 根据用户ID获取用户和校友关系
     *
     * @param userId 用户ID
     * @return 用户和校友关系列表
     */
    @Override
    public List<Long> selectAlumniIdsByUserId(Long userId) {
        List<UserAlumniEntity> list = lambdaQuery().eq(UserAlumniEntity::getUserId, userId).list();
        return list.stream().map(UserAlumniEntity::getAlumniId).collect(Collectors.toList());
    }

    /**
     * 根据用户ID列表查询用户与校友档案的映射关系
     *
     * @param userIds 用户ID列表
     * @return 用户ID到校友档案ID列表的映射
     */
    @Override
    public Map<Long, List<Long>> selectUserIdToAlumniIdsMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }

        // 查询用户与校友档案的关系
        List<UserAlumniEntity> relations = lambdaQuery()
                .in(UserAlumniEntity::getUserId, userIds)
                .list();

        // 按用户ID分组，收集对应的校友档案ID列表
        return relations.stream()
                .collect(Collectors.groupingBy(
                        UserAlumniEntity::getUserId,
                        Collectors.mapping(UserAlumniEntity::getAlumniId, Collectors.toList())
                ));
    }

    /**
     * 根据校友ID获取用户和校友关系
     *
     * @param alumniId 校友ID
     * @return 用户和校友关系
     */
    @Override
    public List<UserAlumniEntity> getByAlumniId(Long alumniId) {
        return lambdaQuery().eq(UserAlumniEntity::getAlumniId, alumniId).list();
    }
}
