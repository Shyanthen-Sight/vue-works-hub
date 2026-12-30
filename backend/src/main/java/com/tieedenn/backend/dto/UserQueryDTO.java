package com.tieedenn.backend.dto;

import com.tieedenn.backend.common.PageQuery;
import lombok.Data;

@Data
public class UserQueryDTO extends PageQuery {
    private String keyword;
    private String role;
}
