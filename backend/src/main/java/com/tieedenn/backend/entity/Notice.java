package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private Integer isPinned;
    private Long creatorId;
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
