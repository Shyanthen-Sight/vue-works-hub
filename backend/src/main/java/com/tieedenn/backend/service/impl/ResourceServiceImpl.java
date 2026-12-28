package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.PageQuery;
import com.tieedenn.backend.service.ResourceService;
import com.tieedenn.backend.vo.ResourceItemVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 服务器资源模块实现（本期空实现）。
 * 契约允许本期不接远程服务器：不新建 Mapper、不连远程、不访问外网，
 * 无论是否配置 resource.base-url，都返回 PageBean.empty()（total=0、list=[]）。
 * 等部署拿到老师服务器地址后，只改本类 page 方法，Controller / VO / 接口契约都不变。
 */
@Service
public class ResourceServiceImpl implements ResourceService {

    /** 远程资源服务器地址，未配置时为空字符串（冒号后的空值就是默认值，保证没配也能启动） */
    @Value("${resource.base-url:}")
    private String baseUrl;

    @Override
    public PageBean<ResourceItemVO> page(PageQuery q, String type, String keyword) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return PageBean.empty();
        }
        // TODO 按 5.3 节对接老师服务器：拉取列表 → 按 type/keyword 过滤 → 内存分页
        return PageBean.empty();
    }
}
