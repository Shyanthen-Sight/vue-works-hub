package com.tieedenn.backend.vo;

import lombok.Data;
import java.util.List;

/**
 * 分类对象（树形）
 */
@Data
public class CategoryVO {

    /** 分类 ID */
    private Long id;

    /** 名称 */
    private String name;

    /** 父分类 ID */
    private Long parentId;

    /** 排序 */
    private Integer sort;

    /** 子分类，叶子为空数组 */
    private List<CategoryVO> children;
}
