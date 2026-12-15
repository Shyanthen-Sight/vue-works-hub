package com.tieedenn.backend.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页结果封装：total 总条数，list 当前页数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageBean<T> implements Serializable {
    private long total;
    private List<T> list;

    public static <T> PageBean<T> of(Long total, List<T> list) {
        return new PageBean<>(total == null ? 0L : total,
                list == null ? new ArrayList<>() : list);
    }


    public static <T> PageBean<T> empty() {
        return new PageBean<>(0L, new ArrayList<>());
    }
}


