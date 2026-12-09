package com.tieedenn.backend.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 看板统计对象
 */
@Data
public class DashboardVO {

    /** 作品总数 */
    private Integer workTotal;

    /** 待审核数 */
    private Integer pendingCount;

    /** 已通过数 */
    private Integer passedCount;

    /** 优秀数 */
    private Integer excellentCount;

    /** 月度趋势 month / count */
    private List<Map<String, Object>> monthlyTrend;

    /** 分类分布 name / value */
    private List<Map<String, Object>> categoryDistribution;

    /** 热度排行 workId / title / viewCount / likeCount */
    private List<Map<String, Object>> hotRanking;

    /** 标签词频 name / value */
    private List<Map<String, Object>> tagCloud;
}
