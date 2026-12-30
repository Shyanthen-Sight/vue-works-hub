package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class LoginLogQueryDTO extends PageQuery {
    private String keyword;
    private String type;
    private Boolean success;
    private String startTime;
    private String endTime;
}
