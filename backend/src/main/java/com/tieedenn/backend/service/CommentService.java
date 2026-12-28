package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.CommentDTO;
import com.tieedenn.backend.dto.CommentQueryDTO;
import com.tieedenn.backend.vo.CommentVO;

/**
 * 评论模块（4.6）业务接口。
 */
public interface CommentService {

    /** 按 workId 分页查询某作品的评论列表（带评论人 username） */
    PageBean<CommentVO> page(CommentQueryDTO q);

    /** 当前登录用户发表评论：校验作品存在、内容非空且不超过 500 字，返回新评论 id */
    Long add(CommentDTO dto);

    /** 按 id 删除评论，不存在抛「评论不存在」 */
    void delete(Long id);
}
