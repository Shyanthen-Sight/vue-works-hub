package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Task {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private Long creatorId;
    private Long categoryId;
    private String status;
    private LocalDateTime createTime;
}
