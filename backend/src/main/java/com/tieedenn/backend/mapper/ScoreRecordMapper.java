package com.tieedenn.backend.mapper;

/**
 * score_record 表（作品评分记录）的数据访问接口，SQL 写在 resources/mapper/ScoreRecordMapper.xml。
 * 评分模块（4.7）的其余方法后续再补，这里先放作品级联删除需要的一条。
 */
public interface ScoreRecordMapper {

    /** 删除某作品的全部评分记录（作品级联删除时用） */
    int deleteByWorkId(Long workId);
}
