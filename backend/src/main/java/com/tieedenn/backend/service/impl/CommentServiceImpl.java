package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.CommentDTO;
import com.tieedenn.backend.dto.CommentQueryDTO;
import com.tieedenn.backend.entity.Comment;
import com.tieedenn.backend.mapper.CommentMapper;
import com.tieedenn.backend.mapper.WorkMapper;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.CommentService;
import com.tieedenn.backend.vo.CommentVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论模块实现：分页查评论、发表评论、管理员删评论。
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final WorkMapper workMapper;

    public CommentServiceImpl(CommentMapper commentMapper, WorkMapper workMapper) {
        this.commentMapper = commentMapper;
        this.workMapper = workMapper;
    }

    /**
     * 按作品分页查评论。
     * 必须带 workId（不传会把全站评论混在一起分页）；排序方向只允许 asc/desc，其余按 desc 处理。
     */
    @Override
    public PageBean<CommentVO> page(CommentQueryDTO q) {
        CommentQueryDTO query = q == null ? new CommentQueryDTO() : q;
        if (query.getWorkId() == null) {
            throw new BusinessException("作品 ID 不能为空");
        }

        String sortOrder = "asc".equalsIgnoreCase(query.getSortOrder()) ? "asc" : "desc";
        // PageHelper.startPage 必须紧挨着查询语句，中间不能插别的 SQL
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<CommentVO> list = commentMapper.selectPage(query.getWorkId(), sortOrder);
        long total = new PageInfo<>(list).getTotal();
        return PageBean.of(total, list);
    }

    /**
     * 发表评论。
     * 校验顺序：参数 → 作品存在 → 内容 trim 后非空且 ≤ 500 字；
     * 评论人固定取当前登录用户（UserContext），不允许前端传 userId；落库存 trim 后的内容。
     */
    @Override
    public Long add(CommentDTO dto) {
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (dto.getWorkId() == null || workMapper.selectById(dto.getWorkId()) == null) {
            throw new BusinessException("作品不存在");
        }

        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (content.isEmpty() || content.length() > 500) {
            throw new BusinessException("评论内容不能为空或超过 500 字");
        }

        Comment comment = new Comment();
        comment.setWorkId(dto.getWorkId());
        comment.setUserId(UserContext.userId());
        comment.setContent(content);
        commentMapper.insert(comment);
        return comment.getId();
    }

    /** 管理员删除评论：影响 0 行说明评论不存在，不能静默成功 */
    @Override
    public void delete(Long id) {
        if (commentMapper.deleteById(id) == 0) {
            throw new BusinessException("评论不存在");
        }
    }
}
