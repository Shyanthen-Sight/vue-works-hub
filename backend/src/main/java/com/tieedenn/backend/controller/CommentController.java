package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.CommentDTO;
import com.tieedenn.backend.dto.CommentQueryDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.CommentService;
import com.tieedenn.backend.vo.CommentVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 评论模块接口：按作品分页查评论、发表评论、管理员删除评论。
 * 统一前缀 /api/comments，业务逻辑全部委托给 CommentService。
 */
@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /** 按作品分页查询评论列表（workId 必传，pageNum/pageSize/sortOrder 可选） */
    @GetMapping
    public Result<PageBean<CommentVO>> list(CommentQueryDTO q) {
        return Result.success(commentService.page(q));
    }

    /** 当前登录用户发表评论，返回新评论 id */
    @PostMapping
    public Result<Long> add(@RequestBody CommentDTO dto) {
        return Result.success(commentService.add(dto));
    }

    /** 管理员删除评论 */
    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return Result.success();
    }
}
