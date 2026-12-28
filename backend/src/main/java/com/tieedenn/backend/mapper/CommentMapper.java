package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.Comment;
import com.tieedenn.backend.vo.CommentVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * comment 表（作品评论）的数据访问接口，SQL 写在 resources/mapper/CommentMapper.xml。
 */
public interface CommentMapper {

    /**
     * 按作品分页查评论列表（LEFT JOIN sys_user 取评论人 username）。
     * PageHelper 会自动在 SQL 末尾拼 LIMIT；sortOrder 由 Service 归一化为 asc/desc 后传入。
     */
    List<CommentVO> selectPage(@Param("workId") Long workId, @Param("sortOrder") String sortOrder);

    /** 按 id 查评论实体 */
    Comment selectById(Long id);

    /** 新增评论，自增主键回填到 comment.id */
    int insert(Comment comment);

    /** 按 id 删除评论，返回影响行数（0 = 评论不存在） */
    int deleteById(Long id);

    /** 删除某作品的全部评论（删除作品时级联清理用） */
    int deleteByWorkId(Long workId);
}
