package com.tieedenn.backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NoticeAttachment {
    private Long id;
    private Long noticeId;
    private String fileId;
    private String fileName;
    private String type;
    private Long size;
    private LocalDateTime createTime;
}
