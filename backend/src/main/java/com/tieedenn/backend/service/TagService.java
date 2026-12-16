package com.tieedenn.backend.service;

import com.tieedenn.backend.dto.TagDTO;
import com.tieedenn.backend.vo.TagVO;

import java.util.List;

public interface TagService {
    List<TagVO> list();

    Integer create(TagDTO dto);

    void rename(Integer id, TagDTO dto);

    void delete(Integer id);
}
