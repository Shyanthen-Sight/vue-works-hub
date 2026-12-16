package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.Tag;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface TagMapper {

    List<Tag> selectAll();

    Tag selectById(Integer id);

    int countByName(@Param("name") String name, @Param("excludeId") Integer excludeId);

    int countWorkRef(Integer tagId);

    int insert(Tag tag);

    int update(Tag tag);

    int deleteById(Integer id);

    List<Map<String, Object>> selectTagCloud();
}
