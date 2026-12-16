package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.TagDTO;
import com.tieedenn.backend.entity.Tag;
import com.tieedenn.backend.mapper.TagMapper;
import com.tieedenn.backend.service.TagService;
import com.tieedenn.backend.vo.TagVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    private static final int MAX_NAME_LENGTH = 20;

    private final TagMapper tagMapper;

    public TagServiceImpl(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    @Override
    public List<TagVO> list() {
        List<Tag> tags = tagMapper.selectAll();
        List<TagVO> result = new ArrayList<>(tags.size());
        for (Tag tag : tags) {
            TagVO vo = new TagVO();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            result.add(vo);
        }
        return result;
    }

    @Override
    public Integer create(TagDTO dto) {
        String name = normalizeName(dto);
        if (tagMapper.countByName(name, null) > 0) {
            throw new BusinessException("标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setName(name);
        tagMapper.insert(tag);
        return tag.getId();
    }

    @Override
    public void rename(Integer id, TagDTO dto) {
        if (tagMapper.selectById(id) == null) {
            throw new BusinessException("标签不存在");
        }
        String name = normalizeName(dto);
        if (tagMapper.countByName(name, id) > 0) {
            throw new BusinessException("标签名称已存在");
        }
        Tag tag = new Tag();
        tag.setId(id);
        tag.setName(name);
        tagMapper.update(tag);
    }

    @Override
    public void delete(Integer id) {
        if (tagMapper.selectById(id) == null) {
            throw new BusinessException("标签不存在");
        }
        if (tagMapper.countWorkRef(id) > 0) {
            throw new BusinessException("该标签已被作品引用，不可删除");
        }
        tagMapper.deleteById(id);
    }

    private String normalizeName(TagDTO dto) {
        String name = dto == null || dto.getName() == null ? null : dto.getName().trim();
        if (name == null || name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            throw new BusinessException("标签名称不能为空或超过 20 字");
        }
        return name;
    }
}
