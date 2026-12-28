package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.ScoreDTO;
import com.tieedenn.backend.dto.ScoreUpdateDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.ScoreService;
import com.tieedenn.backend.vo.ScoreSummaryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 评分模块接口：提交评分（admin）、修改评分（admin）、查询评分汇总（登录）。
 * 统一前缀 /api/scores，业务逻辑全部委托给 ScoreService。
 */
@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    /** 管理员首次给作品评分（四维 1~5），返回重算后的作品均分 */
    @PostMapping
    @RequireRole("admin")
    public Result<Double> submit(@RequestBody ScoreDTO dto) {
        return Result.success(scoreService.submit(dto));
    }

    /** 管理员修改自己对该作品的评分（四维全部必填），返回重算后的作品均分 */
    @PutMapping("/{workId}")
    @RequireRole("admin")
    public Result<Double> update(@PathVariable Long workId, @RequestBody ScoreUpdateDTO dto) {
        return Result.success(scoreService.update(workId, dto));
    }

    /** 查询某作品的评分汇总：均分、评分条数、评分明细列表 */
    @GetMapping("/{workId}")
    public Result<ScoreSummaryVO> detail(@PathVariable Long workId) {
        return Result.success(scoreService.summary(workId));
    }
}
