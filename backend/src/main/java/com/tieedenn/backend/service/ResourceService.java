package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.PageQuery;
import com.tieedenn.backend.vo.ResourceItemVO;

/**
 * 服务器资源模块（4.9）业务接口。
 */
public interface ResourceService {

    /** 分页查询服务器资源；本期直接返回 PageBean.empty()，预留 TODO 对接远程服务器 */
    PageBean<ResourceItemVO> page(PageQuery q, String type, String keyword);
}
