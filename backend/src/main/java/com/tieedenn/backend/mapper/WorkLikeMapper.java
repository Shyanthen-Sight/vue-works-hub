package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.WorkLike;
import org.apache.ibatis.annotations.Param;

/**
 * work_like 表（作品点赞记录）的数据访问接口，SQL 写在 resources/mapper/WorkLikeMapper.xml。
 */
public interface WorkLikeMapper {

    /** 查某用户是否已点赞某作品（防重复点赞 / 取消前校验） */
    WorkLike selectByWorkAndUser(@Param("workId") Long workId, @Param("userId") Long userId);

    /** 新增一条点赞记录 */
    int insert(WorkLike like);

    /** 取消点赞：删除该用户对该作品的点赞记录 */
    int deleteByWorkAndUser(@Param("workId") Long workId, @Param("userId") Long userId);

    /** 删除某作品的全部点赞记录（删除作品级联用） */
    int deleteByWorkId(Long workId);
}
