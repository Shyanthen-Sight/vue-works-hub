package com.tieedenn.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class WorkUpdateDTO {
    private String title;
    private String description;
    private Long categoryId;
    private List<Integer> tagIds;
    private String fileId;
    private String coverFileId;
}
