package com.tieedenn.backend.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * work_tag 表（作品-标签关联）的数据访问接口，SQL 写在 resources/mapper/WorkTagMapper.xml。
 */
public interface WorkTagMapper {

    /** 批量插入作品-标签关联（foreach 拼多组 VALUES） */
    int insertBatch(@Param("workId") Long workId, @Param("tagIds") List<Integer> tagIds);

    /** 删除某作品的全部标签关联（编辑标签、删除作品时用） */
    int deleteByWorkId(Long workId);
}
