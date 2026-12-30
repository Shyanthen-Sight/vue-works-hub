package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class NoticeQueryDTO extends PageQuery {
    private String keyword;
    private Boolean confirmed;
    private Boolean pinned;
}
