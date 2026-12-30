package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class NoticeVO {
    private Long id;
    private String title;
    private String content;
    private Boolean isPinned;
    private Long creatorId;
    private String creatorName;
    private List<NoticeAttachmentVO> attachments;
    private Integer readCount;
    private Integer totalUserCount;
    private Boolean confirmed;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime confirmTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
