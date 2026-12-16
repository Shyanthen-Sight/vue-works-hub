package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.CategoryDTO;
import com.tieedenn.backend.entity.Category;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CategoryMapper {

    List<Category> selectAll();

    int countSibling(@Param("parentId") Long parentId, @Param("name") String name,@Param("excludeId") Long excludeId);

    Category selectById(Long id);

    int insert(Category category);

//    void update(Long id, CategoryDTO dto);

    void update(Category category);

    int countChildren(Long id);

    int countWorks(Long id);

    void deleteById(Long id);
}
