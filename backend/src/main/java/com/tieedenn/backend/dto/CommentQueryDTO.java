package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class CommentQueryDTO extends PageQuery {
    private Long workId;
}
