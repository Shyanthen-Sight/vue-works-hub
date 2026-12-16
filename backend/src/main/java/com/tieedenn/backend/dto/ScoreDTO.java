package com.tieedenn.backend.dto;

import lombok.Data;

@Data
public class ScoreDTO {
    private Long workId;
    private Integer uiUx;
    private Integer codeQuality;
    private Integer completeness;
    private Integer innovation;
}
