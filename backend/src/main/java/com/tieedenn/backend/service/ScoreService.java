package com.tieedenn.backend.service;

import com.tieedenn.backend.dto.ScoreDTO;
import com.tieedenn.backend.dto.ScoreUpdateDTO;
import com.tieedenn.backend.vo.ScoreSummaryVO;

/**
 * 评分模块（4.7）业务接口。
 */
public interface ScoreService {

    /** 首次评分：校验四维 + 防重复评分 → 插入记录 → 重算作品均分并回写 → 返回作品均分 */
    Double submit(ScoreDTO dto);

    /** 改分：校验四维 + 查原记录 → 覆盖四维/均分/时间 → 重算作品均分并回写 → 返回作品均分 */
    Double update(Long workId, ScoreUpdateDTO dto);

    /** 评分汇总：校验作品存在 → 查明细（带 raterName）→ 返回均分、条数、明细 */
    ScoreSummaryVO summary(Long workId);
}
