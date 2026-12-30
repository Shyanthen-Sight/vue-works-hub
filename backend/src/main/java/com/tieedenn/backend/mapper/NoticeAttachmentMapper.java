package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.NoticeAttachment;
import com.tieedenn.backend.vo.NoticeAttachmentVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeAttachmentMapper {
    List<NoticeAttachmentVO> selectByNoticeId(@Param("noticeId") Long noticeId);

    int insert(NoticeAttachment attachment);

    int deleteByNoticeId(@Param("noticeId") Long noticeId);
}
