package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.mapper.TagMapper;
import com.tieedenn.backend.mapper.WorkMapper;
import com.tieedenn.backend.service.DashboardService;
import com.tieedenn.backend.vo.DashboardVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 看板统计实现：只读、不缓存、不加事务，每次请求查实时数据。
 * 不新建 Mapper，直接复用 WorkMapper 的 5 个统计方法和 TagMapper.selectTagCloud()。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final WorkMapper workMapper;
    private final TagMapper tagMapper;

    public DashboardServiceImpl(WorkMapper workMapper, TagMapper tagMapper) {
        this.workMapper = workMapper;
        this.tagMapper = tagMapper;
    }

    /**
     * 组装看板 8 个字段：
     *   workTotal / pendingCount / passedCount（含优秀）/ excellentCount
     *   monthlyTrend / categoryDistribution / hotRanking / tagCloud
     * 空表时 4 个数组字段也必须是 [] 而不是 null，前端图表才不会崩。
     */
    @Override
    public DashboardVO statistics() {
        DashboardVO vo = new DashboardVO();
        vo.setWorkTotal(workMapper.countAll());
        vo.setPendingCount(workMapper.countByStatuses(List.of("pending")));
        vo.setPassedCount(workMapper.countByStatuses(List.of("passed", "excellent")));
        vo.setExcellentCount(workMapper.countByStatuses(List.of("excellent")));

        vo.setMonthlyTrend(nullSafe(workMapper.countMonthly()));
        vo.setCategoryDistribution(nullSafe(workMapper.countByCategory()));
        vo.setHotRanking(nullSafe(workMapper.selectHotRanking(10)));
        vo.setTagCloud(nullSafe(tagMapper.selectTagCloud()));
        return vo;
    }

    /** 查询结果为空时返回空 List，避免前端拿到 null */
    private List<Map<String, Object>> nullSafe(List<Map<String, Object>> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
