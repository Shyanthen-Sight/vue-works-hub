package com.tieedenn.backend.service;

import com.tieedenn.backend.vo.DashboardVO;

/**
 * 看板模块（4.8）业务接口。
 */
public interface DashboardService {

    /** 汇总看板数据：4 个计数 + 4 个统计数组，组装 DashboardVO 返回 */
    DashboardVO statistics();
}
