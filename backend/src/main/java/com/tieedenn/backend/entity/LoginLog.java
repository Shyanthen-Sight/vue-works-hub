package com.tieedenn.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LoginLog {
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private String type;
    private Boolean success;
    private String msg;
    private String ip;
    private LocalDateTime createTime;
}
