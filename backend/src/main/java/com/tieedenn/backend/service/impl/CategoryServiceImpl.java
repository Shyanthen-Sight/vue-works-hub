package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.CategoryDTO;
import com.tieedenn.backend.entity.Category;
import com.tieedenn.backend.mapper.CategoryMapper;
import com.tieedenn.backend.service.CategoryService;
import com.tieedenn.backend.vo.CategoryVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryVO> tree() {
        List<Category> all = categoryMapper.selectAll();
        Map<Long, CategoryVO> map = new LinkedHashMap<>();
        List<CategoryVO> roots = new ArrayList<>();

        // 第一遍：每个分类先包成 VO，放进 map，key 是分类 id
        for (Category c : all) {
            CategoryVO vo = new CategoryVO();
            vo.setId(c.getId());
            vo.setName(c.getName());
            vo.setParentId(c.getParentId());
            vo.setSort(c.getSort());
            vo.setChildren(new ArrayList<>());   // 叶子节点也要是 []，不能是 null
            map.put(vo.getId(), vo);
        }

        // 第二遍：按 parentId 挂到父节点的 children 里，parentId=0 的就是顶层
        for (CategoryVO vo : map.values()) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0L) {
                roots.add(vo);
            } else {
                CategoryVO parent = map.get(parentId);
                if (parent == null) {
                    // 脏数据：父分类不存在，当顶层处理，避免整个列表查不出来
                    roots.add(vo);
                } else {
                    parent.getChildren().add(vo);
                }
            }
        }
        return roots;
    }


    @Override
    public Long create(CategoryDTO dto) {
        if (dto == null || dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        String name = dto.getName().trim();
        // 数据库 name 是 VARCHAR(50)，超长在这里拦下，避免插入时抛数据库异常变成 500
        if (name.length() > 50) {
            throw new BusinessException("分类名称不能超过 50 个字符");
        }

        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        if (parentId != 0L && categoryMapper.selectById(parentId) == null) {
            throw new BusinessException("父分类不存在");
        }

        if (categoryMapper.countSibling(parentId, name, null) > 0) {
            throw new BusinessException("同级已存在同名分类");
        }

        Category category = new Category();
        category.setName(name);
        category.setParentId(parentId);
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        categoryMapper.insert(category);
        return category.getId();
    }

    @Override
    public void update(Long id, CategoryDTO dto) {
        Category exist = categoryMapper.selectById(id);
        if(exist==null){
            throw new BusinessException("分类不存在");
        }

        String name=dto.getName()==null?null:dto.getName().trim();
        if(name==null||name.isEmpty()){
            throw new BusinessException("分类名称不能为空");
        }
        if (name.length() > 50) {
            throw new BusinessException("分类名称不能超过 50 个字符");
        }
        Long parentId=dto.getParentId()==null? 0L:dto.getParentId();
        if(parentId!=0L){
            if(parentId.equals(id)){
                throw new BusinessException("父分类不能是自身");
            }
            if(categoryMapper.selectById(parentId)==null){
                throw new BusinessException("父分类不存在");
            }
            // 从新父级一路向上追溯，如果途中经过当前分类，说明改完会形成环
            Set<Long> visited = new HashSet<>();
            Long cursor = parentId;
            while (cursor != null && cursor != 0L && visited.add(cursor)) {
                if (cursor.equals(id)) {
                    throw new BusinessException("父分类不能是当前分类的子分类");
                }
                Category ancestor = categoryMapper.selectById(cursor);
                if (ancestor == null) {
                    break;
                }
                cursor = ancestor.getParentId();
            }
        }
        if(categoryMapper.countSibling(parentId,name,id)>0){
            throw new BusinessException("同级已存在同名分类");
        }

        Category category = new Category();
        category.setId(id);
        category.setName(name);
        category.setParentId(parentId);
        category.setSort(dto.getSort() == null ? exist.getSort() : dto.getSort());
        categoryMapper.update(category);
    }

    @Override
    public void delete(Long id) {
        Category exist = categoryMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("分类不存在");
        }
        if (categoryMapper.countChildren(id) > 0) {
            throw new BusinessException("该分类下存在子分类，不可删除");
        }
        if (categoryMapper.countWorks(id) > 0) {
            throw new BusinessException("该分类已被作品引用，不可删除");
        }
        categoryMapper.deleteById(id);
    }

}
