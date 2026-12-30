package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.PageQuery;
import com.tieedenn.backend.dto.NoticeDTO;
import com.tieedenn.backend.dto.NoticePinDTO;
import com.tieedenn.backend.dto.NoticeQueryDTO;
import com.tieedenn.backend.entity.Notice;
import com.tieedenn.backend.vo.NoticeAttachmentVO;
import com.tieedenn.backend.vo.NoticeReaderVO;
import com.tieedenn.backend.vo.NoticeVO;
import org.springframework.web.multipart.MultipartFile;

public interface NoticeService {
        PageBean<NoticeVO> page(NoticeQueryDTO q);                       // 公告分页列表（含当前用户确认态）
        Integer unreadCount();                                            // 当前用户未确认公告数
        NoticeVO detail(Long id);                                         // 公告详情（已删除抛公告不存在）
        Long create(NoticeDTO dto);                                       // 发布公告，返回新公告 id
        void update(Long id, NoticeDTO dto);                              // 编辑公告（全选填 + 附件全量替换）
        void delete(Long id);                                             // 逻辑删除公告
        void pin(Long id, NoticePinDTO dto);                              // 设置 / 取消置顶
        void confirm(Long id);                                            // 当前用户已读确认（幂等）
        PageBean<NoticeReaderVO> readers(Long id, PageQuery q, Boolean confirmed); // 确认名单（admin）
        NoticeAttachmentVO uploadAttachment(MultipartFile file, String type);      // 上传公告附件或正文图片

}
