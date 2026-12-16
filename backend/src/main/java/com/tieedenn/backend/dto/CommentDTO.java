package com.tieedenn.backend.dto;

import lombok.Data;

@Data
public class CommentDTO {
    private Long workId;
    private String content;
}
