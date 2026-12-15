package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScoreRecord {
    private Long id;
    private Long workId;
    private Long raterId;
    private Integer uiUx;
    private Integer codeQuality;
    private Integer completeness;
    private Integer innovation;
    private Double avgScore;
    private LocalDateTime createTime;
}
