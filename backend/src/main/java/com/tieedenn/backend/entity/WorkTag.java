package com.tieedenn.backend.entity;

import lombok.Data;

@Data
public class WorkTag {
    private Long id;
    private Long workId;
    private Integer tagId;
}
