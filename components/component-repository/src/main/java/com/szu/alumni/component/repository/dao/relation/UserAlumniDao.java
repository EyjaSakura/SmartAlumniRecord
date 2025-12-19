package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:02
 */
public interface UserAlumniDao extends IService<UserAlumniEntity> {
    /**
     * 根据用户ID和校友ID获取用户和校友关系
     * @param userId 用户ID
     * @param alumniId 校友ID
     * @return 用户和校友关系
     */
    UserAlumniEntity getByUserIdAndAlumniId(@NotNull Long userId, @NotNull Long alumniId);

    /**
     * 根据用户ID获取用户和校友关系
     * @param userId 用户ID
     * @return 用户和校友关系列表
     */
    List<Long> selectAlumniIdsByUserId(@NotNull Long userId);

    /**
     * 根据用户ID列表查询用户与校友档案的映射关系
     * @param userIds 用户ID列表
     * @return 用户ID到校友档案ID列表的映射
     */
    Map<Long, List<Long>> selectUserIdToAlumniIdsMap(List<Long> userIds);

    /**
     * 根据校友ID获取用户和校友关系
     * @param alumniId 校友ID
     * @return 用户和校友关系
     */
    List<UserAlumniEntity> getByAlumniId(Long alumniId);
}
