package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLogVO {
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
