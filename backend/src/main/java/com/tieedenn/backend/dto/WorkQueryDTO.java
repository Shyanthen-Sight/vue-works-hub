package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class WorkQueryDTO extends PageQuery {
    private Long taskId;
    private Long categoryId;
    private String tagIds;
    private String status;
    private String keyword;
    private Double minScore;
    private Double maxScore;
}
