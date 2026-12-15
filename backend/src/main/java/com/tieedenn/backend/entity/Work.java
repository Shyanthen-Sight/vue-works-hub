package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Work {
    private Long id;
    private Long taskId;
    private String title;
    private String description;
    private String coverFileId;
    private String fileId;
    private String status;
    private Long studentId;
    private Long categoryId;
    private Double avgScore;
    private Integer viewCount;
    private Integer likeCount;
    private LocalDateTime createTime;
}
