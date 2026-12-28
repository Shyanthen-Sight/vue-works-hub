package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.service.DashboardService;
import com.tieedenn.backend.vo.DashboardVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 看板模块接口：首页统计数据。
 * 统一前缀 /api/dashboard；不加 @RequireRole，任何登录用户都能访问。
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** 看板统计：作品计数 + 月度趋势 + 分类分布 + 热门排行 + 标签云 */
    @GetMapping("/statistics")
    public Result<DashboardVO> statistics() {
        return Result.success(dashboardService.statistics());
    }
}
