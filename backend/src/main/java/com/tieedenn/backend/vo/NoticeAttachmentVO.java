package com.tieedenn.backend.vo;

import lombok.Data;

@Data
public class NoticeAttachmentVO {
    private String fileId;
    private String fileName;
    private String type;
    private Long size;
}
