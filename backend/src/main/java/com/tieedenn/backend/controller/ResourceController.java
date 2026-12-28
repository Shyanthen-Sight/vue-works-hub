package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.PageQuery;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.service.ResourceService;
import com.tieedenn.backend.vo.ResourceItemVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务器资源模块接口：分页查询服务器资源（本期固定返回空分页）。
 * 统一前缀 /api/resources；type / keyword 是可选参数，必须 required = false，否则不传就报参数缺失。
 */
@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    /** 分页查询服务器资源列表（可按 type / keyword 筛选）；本期返回 {"total":0,"list":[]} */
    @GetMapping
    public Result<PageBean<ResourceItemVO>> list(PageQuery q,
                                                @RequestParam(required = false) String type,
                                                @RequestParam(required = false) String keyword) {
        return Result.success(resourceService.page(q, type, keyword));
    }
}
