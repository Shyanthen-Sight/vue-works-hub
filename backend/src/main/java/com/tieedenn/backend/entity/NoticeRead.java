package com.tieedenn.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoticeRead {
    private Long id;
    private Long noticeId;
    private Long userId;
    private LocalDateTime confirmTime;
}
