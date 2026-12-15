package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WorkLike {
    private Long id;
    private Long workId;
    private Long userId;
    private LocalDateTime createTime;
}
