package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class OperationLogQueryDTO extends PageQuery {
    private String keyword;
    private String module;
    private String method;
    private Boolean success;
    private String startTime;
    private String endTime;
}
