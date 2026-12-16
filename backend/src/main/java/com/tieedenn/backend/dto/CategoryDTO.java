package com.tieedenn.backend.dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private String name;
    private Long parentId;
    private Integer sort;
}
