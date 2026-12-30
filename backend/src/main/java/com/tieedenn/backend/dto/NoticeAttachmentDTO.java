package com.tieedenn.backend.dto;

import lombok.Data;

@Data
public class NoticeAttachmentDTO {
    private String fileId;
    private String fileName;
    private String type;
    private Long size;
}
