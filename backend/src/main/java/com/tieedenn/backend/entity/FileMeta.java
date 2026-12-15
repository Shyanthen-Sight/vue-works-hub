package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileMeta {
    private String fileId;
    private String fileName;
    private String filePath;
    private Long size;
    private String type;
    private Long taskId;
    private Long uploaderId;
    private LocalDateTime createTime;
}
