package com.tieedenn.backend.mapper;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.dto.NoticeQueryDTO;
import com.tieedenn.backend.entity.Notice;
import com.tieedenn.backend.entity.NoticeAttachment;
import com.tieedenn.backend.vo.NoticeAttachmentVO;
import com.tieedenn.backend.vo.NoticeReaderVO;
import com.tieedenn.backend.vo.NoticeVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
class NoticeMapperIntegrationTest {

    @Autowired
    NoticeMapper noticeMapper;

    @Autowired
    NoticeReadMapper noticeReadMapper;

    @Autowired
    NoticeAttachmentMapper noticeAttachmentMapper;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void cleanNoticeTables() {
        jdbc.update("DELETE FROM notice_attachment");
        jdbc.update("DELETE FROM notice_read");
        jdbc.update("DELETE FROM notice");
    }

    @Test
    void selectPage_excludesDeleted_pinsFirst_totalCorrect() {
        jdbc.update("INSERT INTO notice (title, content, is_pinned, creator_id) VALUES (?,?,?,?)",
                "普通公告", "<p>内容</p>", 0, 1L);
        jdbc.update("INSERT INTO notice (title, content, is_pinned, creator_id) VALUES (?,?,?,?)",
                "置顶公告", "<p>内容</p>", 1, 1L);
        jdbc.update("INSERT INTO notice (title, content, is_pinned, creator_id, deleted) VALUES (?,?,?,?,1)",
                "已删公告", "<p>内容</p>", 1, 1L);

        NoticeQueryDTO q = new NoticeQueryDTO();
        PageHelper.startPage(1, 10);
        List<NoticeVO> list = noticeMapper.selectPage(q, 1L);
        long total = new PageInfo<>(list).getTotal();

        assertEquals(2, total);
        assertEquals(2, list.size());
        assertEquals("置顶公告", list.get(0).getTitle());
        assertEquals("普通公告", list.get(1).getTitle());
        assertFalse(list.stream().anyMatch(v -> "已删公告".equals(v.getTitle())));
    }

    @Test
    void selectPage_confirmedFilterUsesCurrentUser() {
        jdbc.update("INSERT INTO notice (title, content, is_pinned, creator_id) VALUES (?,?,?,?)",
                "公告甲", "<p>内容</p>", 0, 1L);
        jdbc.update("INSERT INTO notice (title, content, is_pinned, creator_id) VALUES (?,?,?,?)",
                "公告乙", "<p>内容</p>", 0, 1L);
        Long noticeId = jdbc.queryForObject("SELECT id FROM notice WHERE title = '公告甲'", Long.class);
        jdbc.update("INSERT INTO notice_read (notice_id, user_id) VALUES (?,?)", noticeId, 6L);

        NoticeQueryDTO q = new NoticeQueryDTO();
        q.setConfirmed(true);
        List<NoticeVO> confirmed = noticeMapper.selectPage(q, 6L);
        assertEquals(1, confirmed.size());
        assertEquals("公告甲", confirmed.get(0).getTitle());
        assertTrue(confirmed.get(0).getConfirmed());
        assertEquals(1, confirmed.get(0).getReadCount());

        List<NoticeVO> forOtherUser = noticeMapper.selectPage(q, 7L);
        assertTrue(forOtherUser.isEmpty());
    }

    @Test
    void insertUpdatePinLogicDeleteAndCountUnread() {
        Notice notice = new Notice();
        notice.setTitle("SQL 插入");
        notice.setContent("<p>正文</p>");
        notice.setIsPinned(0);
        notice.setCreatorId(1L);
        assertEquals(1, noticeMapper.insert(notice));
        assertNotNull(notice.getId());
        Long id = notice.getId();

        NoticeVO detail = noticeMapper.selectDetail(id, 6L);
        assertNotNull(detail);
        assertFalse(detail.getConfirmed());
        assertEquals(0, detail.getReadCount());
        assertTrue(noticeMapper.countUnread(6L) >= 1);

        noticeMapper.updatePin(id, 1);
        assertEquals(1, noticeMapper.selectById(id).getIsPinned());

        notice.setTitle("已编辑");
        notice.setContent("<p>新正文</p>");
        notice.setIsPinned(0);
        noticeMapper.updateById(notice);
        assertEquals("已编辑", noticeMapper.selectById(id).getTitle());

        noticeMapper.logicDeleteById(id);
        assertEquals(1, noticeMapper.selectById(id).getDeleted());
        assertNull(noticeMapper.selectDetail(id, 6L));
    }

    @Test
    void insertIgnoreIsIdempotentAndSelectReadersFilters() {
        jdbc.update("INSERT INTO notice (title, content, creator_id) VALUES (?,?,?)",
                "公告甲", "<p>正文</p>", 1L);
        Long noticeId = jdbc.queryForObject("SELECT MAX(id) FROM notice", Long.class);

        assertEquals(1, noticeReadMapper.insertIgnore(noticeId, 1L));
        assertEquals(0, noticeReadMapper.insertIgnore(noticeId, 1L));
        String firstTime = jdbc.queryForObject(
                "SELECT confirm_time FROM notice_read WHERE notice_id = ? AND user_id = 1",
                String.class, noticeId);
        noticeReadMapper.insertIgnore(noticeId, 1L);
        assertEquals(firstTime, jdbc.queryForObject(
                "SELECT confirm_time FROM notice_read WHERE notice_id = ? AND user_id = 1",
                String.class, noticeId));

        Integer totalUsers = jdbc.queryForObject("SELECT COUNT(*) FROM sys_user", Integer.class);
        assertEquals(totalUsers, noticeReadMapper.selectReaders(noticeId, null).size());

        List<NoticeReaderVO> confirmed = noticeReadMapper.selectReaders(noticeId, true);
        assertEquals(1, confirmed.size());
        assertEquals(1L, confirmed.get(0).getUserId());
        assertTrue(confirmed.get(0).getConfirmed());
        assertNotNull(confirmed.get(0).getConfirmTime());

        List<NoticeReaderVO> unconfirmed = noticeReadMapper.selectReaders(noticeId, false);
        assertEquals(totalUsers - 1, unconfirmed.size());
        assertFalse(unconfirmed.get(0).getConfirmed());
    }

    @Test
    void attachmentInsertSelectAndDeleteByNoticeId() {
        jdbc.update("INSERT INTO notice (title, content, creator_id) VALUES (?,?,?)",
                "公告甲", "<p>正文</p>", 1L);
        Long noticeId = jdbc.queryForObject("SELECT MAX(id) FROM notice", Long.class);

        NoticeAttachment first = new NoticeAttachment();
        first.setNoticeId(noticeId);
        first.setFileId("f_11111111");
        first.setFileName("a.png");
        first.setType("image");
        first.setSize(10L);
        assertEquals(1, noticeAttachmentMapper.insert(first));

        NoticeAttachment second = new NoticeAttachment();
        second.setNoticeId(noticeId);
        second.setFileId("f_22222222");
        second.setFileName("b.pdf");
        second.setType("attachment");
        second.setSize(20L);
        assertEquals(1, noticeAttachmentMapper.insert(second));

        List<NoticeAttachmentVO> list = noticeAttachmentMapper.selectByNoticeId(noticeId);
        assertEquals(2, list.size());
        assertEquals("f_11111111", list.get(0).getFileId());
        assertEquals("b.pdf", list.get(1).getFileName());

        assertEquals(2, noticeAttachmentMapper.deleteByNoticeId(noticeId));
        assertTrue(noticeAttachmentMapper.selectByNoticeId(noticeId).isEmpty());
    }
}
