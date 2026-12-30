package com.tieedenn.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLog {
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private String module;
    private String action;
    private String method;
    private String uri;
    private String params;
    private Boolean success;
    private Integer code;
    private String msg;
    private Integer httpStatus;
    private Long durationMs;
    private String ip;
    private LocalDateTime createTime;
}
