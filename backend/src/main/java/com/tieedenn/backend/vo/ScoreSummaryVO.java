package com.tieedenn.backend.vo;

import lombok.Data;
import java.util.List;

/**
 * 评分汇总对象
 */
@Data
public class ScoreSummaryVO {

    /** 作品 ID */
    private Long workId;

    /** 平均分 */
    private Double avgScore;

    /** 评分条数 */
    private Integer scoreCount;

    /** 明细数组 */
    private List<ScoreRecordVO> records;
}
