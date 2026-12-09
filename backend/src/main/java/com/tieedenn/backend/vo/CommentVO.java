package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论对象
 */
@Data
public class CommentVO {

    /** 评论 ID */
    private Long id;

    /** 作品 ID */
    private Long workId;

    /** 评论人 ID */
    private Long userId;

    /** 评论人展示名 */
    private String username;

    /** 评论内容 */
    private String content;

    /** 评论时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
