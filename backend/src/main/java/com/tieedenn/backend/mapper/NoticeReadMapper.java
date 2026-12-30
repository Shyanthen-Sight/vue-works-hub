package com.tieedenn.backend.mapper;

import com.tieedenn.backend.vo.NoticeReaderVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeReadMapper {
    int insertIgnore(@Param("noticeId") Long noticeId, @Param("userId") Long userId);

    List<NoticeReaderVO> selectReaders(@Param("noticeId") Long noticeId,
                                       @Param("confirmed") Boolean confirmed);
}
