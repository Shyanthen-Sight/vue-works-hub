package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评分明细对象
 */
@Data
public class ScoreRecordVO {

    /** 评分记录 ID */
    private Long id;

    /** 作品 ID */
    private Long workId;

    /** 评分人 ID */
    private Long raterId;

    /** 评分人姓名 */
    private String raterName;

    /** 界面与交互 */
    private Integer uiUx;

    /** 代码质量 */
    private Integer codeQuality;

    /** 完成度 */
    private Integer completeness;

    /** 创新性 */
    private Integer innovation;

    /** 四维均值 */
    private Double avgScore;

    /** 评分时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
