package com.tieedenn.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class NoticeDTO {
    private String title;
    private String content;
    private Boolean isPinned;
    private List<NoticeAttachmentDTO> attachments;
}
