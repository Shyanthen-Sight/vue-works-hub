package com.tieedenn.backend.service;

import com.tieedenn.backend.dto.CategoryDTO;
import com.tieedenn.backend.vo.CategoryVO;
import java.util.List;

public interface CategoryService {

    List<CategoryVO> tree();
    Long create(CategoryDTO dto);
    void update(Long id, CategoryDTO dto);
    void delete(Long id);
}
