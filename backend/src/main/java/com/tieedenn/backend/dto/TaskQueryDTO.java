package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class TaskQueryDTO extends PageQuery {
    private String status;
    private String keyword;
}
