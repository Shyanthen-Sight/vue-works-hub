package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.ScoreRecord;
import com.tieedenn.backend.vo.ScoreRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * score_record 表（作品评分记录）的数据访问接口，SQL 写在 resources/mapper/ScoreRecordMapper.xml。
 */
public interface ScoreRecordMapper {

    /** 查某评分人对某作品的评分记录（判断是否已评 / 改分时取原记录） */
    ScoreRecord selectByWorkAndRater(@Param("workId") Long workId, @Param("raterId") Long raterId);

    /** 查某作品的全部评分明细 VO（LEFT JOIN sys_user 取 raterName，按时间升序） */
    List<ScoreRecordVO> selectVOByWorkId(Long workId);

    /** 新增评分记录，自增主键回填到 score_record.id */
    int insert(ScoreRecord record);

    /** 改分：四维、avg_score、create_time 一起覆盖（按 id） */
    int update(ScoreRecord record);

    /** 某作品所有评分记录的平均分：AVG(avg_score)，没有记录时返回 null */
    Double selectAvgScoreByWorkId(Long workId);

    /** 删除某作品的全部评分记录（删除作品时级联清理用） */
    int deleteByWorkId(Long workId);
}
