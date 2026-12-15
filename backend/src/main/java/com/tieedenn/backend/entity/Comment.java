package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long workId;
    private Long userId;
    private String content;
    private LocalDateTime createTime;
}
