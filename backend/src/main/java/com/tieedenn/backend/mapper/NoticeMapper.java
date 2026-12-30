package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.NoticeQueryDTO;
import com.tieedenn.backend.entity.Notice;
import com.tieedenn.backend.vo.NoticeVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeMapper {
    List<NoticeVO> selectPage(@Param("q") NoticeQueryDTO q,
                              @Param("currentUserId") Long currentUserId);

    NoticeVO selectDetail(@Param("id") Long id,
                          @Param("currentUserId") Long currentUserId);

    Notice selectById(@Param("id") Long id);

    int countUnread(@Param("userId") Long userId);

    int insert(Notice notice);

    int updateById(Notice notice);

    int updatePin(@Param("id") Long id, @Param("isPinned") Integer isPinned);

    int logicDeleteById(@Param("id") Long id);
}
