package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.ScoreDTO;
import com.tieedenn.backend.dto.ScoreUpdateDTO;
import com.tieedenn.backend.entity.ScoreRecord;
import com.tieedenn.backend.mapper.ScoreRecordMapper;
import com.tieedenn.backend.mapper.WorkMapper;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.ScoreService;
import com.tieedenn.backend.vo.ScoreRecordVO;
import com.tieedenn.backend.vo.ScoreSummaryVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评分模块实现。
 * 注意两个「均分」不是同一个：
 *   - score_record.avg_score = 单条评分的四维平均；
 *   - work.avg_score         = 该作品全部评分记录的 AVG(avg_score)，每次评分/改分后都要重算回写。
 * 一次评分要写 score_record 和 work 两张表，所以 submit / update 都加 @Transactional。
 */
@Service
public class ScoreServiceImpl implements ScoreService {

    private final ScoreRecordMapper scoreRecordMapper;
    private final WorkMapper workMapper;

    public ScoreServiceImpl(ScoreRecordMapper scoreRecordMapper, WorkMapper workMapper) {
        this.scoreRecordMapper = scoreRecordMapper;
        this.workMapper = workMapper;
    }

    /**
     * 管理员首次给作品评分。
     * 步骤：作品存在 → 四维校验（1~5 整数）→ 防重复评分 → 计算单条均分并插入
     *       → 重算作品均分并回写 work.avg_score → 返回作品最新均分。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Double submit(ScoreDTO dto) {
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }
        Long workId = dto.getWorkId();
        if (workId == null || workMapper.selectById(workId) == null) {
            throw new BusinessException("作品不存在");
        }

        requireScores(dto.getUiUx(), dto.getCodeQuality(), dto.getCompleteness(), dto.getInnovation());

        // 评分人固定为当前登录管理员，不让前端传；同一评分人对同一作品只有一条记录
        Long raterId = UserContext.userId();
        if (scoreRecordMapper.selectByWorkAndRater(workId, raterId) != null) {
            throw new BusinessException("您已评过该作品，请使用改分接口");
        }

        // 单条记录均分 = 四维平均
        double avg = (dto.getUiUx() + dto.getCodeQuality() + dto.getCompleteness() + dto.getInnovation()) / 4.0;
        ScoreRecord record = new ScoreRecord();
        record.setWorkId(workId);
        record.setRaterId(raterId);
        record.setUiUx(dto.getUiUx());
        record.setCodeQuality(dto.getCodeQuality());
        record.setCompleteness(dto.getCompleteness());
        record.setInnovation(dto.getInnovation());
        record.setAvgScore(avg);
        scoreRecordMapper.insert(record);

        return refreshWorkAvgScore(workId);
    }

    /**
     * 管理员修改自己对该作品的评分（四维全部必填，没有只改一维）。
     * 取原记录覆盖四维与单条均分，并把评分时间刷新为当前时间，再重算作品均分回写。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Double update(Long workId, ScoreUpdateDTO dto) {
        if (workId == null || workMapper.selectById(workId) == null) {
            throw new BusinessException("作品不存在");
        }
        if (dto == null) {
            dto = new ScoreUpdateDTO();
        }

        requireScores(dto.getUiUx(), dto.getCodeQuality(), dto.getCompleteness(), dto.getInnovation());

        Long raterId = UserContext.userId();
        ScoreRecord record = scoreRecordMapper.selectByWorkAndRater(workId, raterId);
        if (record == null) {
            throw new BusinessException("尚未对该作品评分，无法改分");
        }

        record.setUiUx(dto.getUiUx());
        record.setCodeQuality(dto.getCodeQuality());
        record.setCompleteness(dto.getCompleteness());
        record.setInnovation(dto.getInnovation());
        record.setAvgScore((dto.getUiUx() + dto.getCodeQuality() + dto.getCompleteness() + dto.getInnovation()) / 4.0);
        record.setCreateTime(LocalDateTime.now());  // 契约：改分后刷新评分时间
        scoreRecordMapper.update(record);

        return refreshWorkAvgScore(workId);
    }

    /**
     * 评分汇总：均分、评分条数、明细列表。
     * 没有评分记录时：scoreCount = 0、avgScore = 0.0、records = []（空数组，不是 null）。
     */
    @Override
    public ScoreSummaryVO summary(Long workId) {
        if (workId == null || workMapper.selectById(workId) == null) {
            throw new BusinessException("作品不存在");
        }

        List<ScoreRecordVO> records = scoreRecordMapper.selectVOByWorkId(workId);
        if (records == null) {
            records = new ArrayList<>();
        }
        Double avg = records.isEmpty() ? 0.0 : scoreRecordMapper.selectAvgScoreByWorkId(workId);
        if (avg == null) {
            avg = 0.0;
        }

        ScoreSummaryVO vo = new ScoreSummaryVO();
        vo.setWorkId(workId);
        vo.setAvgScore(avg);
        vo.setScoreCount(records.size());
        vo.setRecords(records);
        return vo;
    }

    /** 重算作品均分（该作品全部评分记录的 AVG(avg_score)）并回写 work.avg_score，返回新均分 */
    private Double refreshWorkAvgScore(Long workId) {
        Double workAvg = scoreRecordMapper.selectAvgScoreByWorkId(workId);
        double newAvg = workAvg == null ? 0.0 : workAvg;
        workMapper.updateAvgScore(workId, newAvg);
        return newAvg;
    }

    /** 四维分数必须都是 1~5 的整数（null / 0 / 6 都不行） */
    private void requireScores(Integer... scores) {
        for (Integer s : scores) {
            if (s == null || s < 1 || s > 5) {
                throw new BusinessException("评分须为 1~5 的整数");
            }
        }
    }
}
