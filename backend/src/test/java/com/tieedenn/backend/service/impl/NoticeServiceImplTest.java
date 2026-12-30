package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.PageQuery;
import com.tieedenn.backend.dto.NoticeAttachmentDTO;
import com.tieedenn.backend.dto.NoticeDTO;
import com.tieedenn.backend.dto.NoticePinDTO;
import com.tieedenn.backend.dto.NoticeQueryDTO;
import com.tieedenn.backend.entity.FileMeta;
import com.tieedenn.backend.entity.Notice;
import com.tieedenn.backend.entity.NoticeAttachment;
import com.tieedenn.backend.mapper.FileMetaMapper;
import com.tieedenn.backend.mapper.NoticeAttachmentMapper;
import com.tieedenn.backend.mapper.NoticeMapper;
import com.tieedenn.backend.mapper.NoticeReadMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.vo.NoticeAttachmentVO;
import com.tieedenn.backend.vo.NoticeReaderVO;
import com.tieedenn.backend.vo.NoticeVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoticeServiceImplTest {

    @Mock NoticeMapper noticeMapper;
    @Mock NoticeReadMapper noticeReadMapper;
    @Mock NoticeAttachmentMapper noticeAttachmentMapper;
    @Mock FileMetaMapper fileMetaMapper;

    @InjectMocks NoticeServiceImpl noticeService;

    @TempDir Path tempDir;

    @BeforeEach
    void setUp() {
        UserContext.set(new TokenStore.Entry(900001L, "900001", "张明", "admin",
                System.currentTimeMillis() + 24 * 60 * 60 * 1000L));
        ReflectionTestUtils.setField(noticeService, "uploadPath", tempDir.toString());
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
        PageHelper.clearPage();
    }

    private NoticeDTO dto(String title, String content) {
        NoticeDTO dto = new NoticeDTO();
        dto.setTitle(title);
        dto.setContent(content);
        return dto;
    }

    private Notice existing(Long id, Integer deleted) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setTitle("旧标题");
        notice.setContent("<p>旧正文</p>");
        notice.setIsPinned(0);
        notice.setCreatorId(900001L);
        notice.setDeleted(deleted);
        return notice;
    }

    private FileMeta meta(String fileId) {
        FileMeta meta = new FileMeta();
        meta.setFileId(fileId);
        meta.setFileName("真实文件名.png");
        meta.setFilePath("notice/" + fileId + ".png");
        meta.setSize(1024L);
        meta.setType("image");
        return meta;
    }

    @Test
    void unreadCount_usesCurrentUser() {
        when(noticeMapper.countUnread(900001L)).thenReturn(3);
        assertEquals(3, noticeService.unreadCount());
    }

    @Test
    void detailMissing_throws() {
        when(noticeMapper.selectDetail(99L, 900001L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> noticeService.detail(99L));
        assertEquals("公告不存在", ex.getMessage());
    }

    @Test
    void detailFillsAttachments() {
        NoticeVO vo = new NoticeVO();
        vo.setId(5L);
        NoticeAttachmentVO att = new NoticeAttachmentVO();
        att.setFileId("f_12345678");
        when(noticeMapper.selectDetail(5L, 900001L)).thenReturn(vo);
        when(noticeAttachmentMapper.selectByNoticeId(5L)).thenReturn(List.of(att));

        NoticeVO result = noticeService.detail(5L);
        assertEquals(1, result.getAttachments().size());
        assertEquals("f_12345678", result.getAttachments().get(0).getFileId());
    }

    @Test
    void createBlankTitle_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.create(dto("   ", "<p>正文</p>")));
        assertEquals("标题不能为空", ex.getMessage());
        verifyNoInteractions(noticeMapper, fileMetaMapper, noticeAttachmentMapper);
    }

    @Test
    void createTooLongTitle_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.create(dto("a".repeat(201), "<p>正文</p>")));
        assertEquals("标题不能超过 200 个字符", ex.getMessage());
    }

    @Test
    void createHtmlOnlyScript_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.create(dto("公告", "<script>alert(1)</script>")));
        assertEquals("公告正文不能为空", ex.getMessage());
        verify(noticeMapper, never()).insert(any());
    }

    @Test
    void createCleansHtmlAndReturnsGeneratedId() {
        NoticeDTO dto = dto("  期末安排  ", "<p>正文</p><script>alert(1)</script>");
        dto.setIsPinned(true);
        doAnswer(inv -> {
            Notice n = inv.getArgument(0);
            n.setId(42L);
            return 1;
        }).when(noticeMapper).insert(any(Notice.class));

        Long id = noticeService.create(dto);
        assertEquals(42L, id);

        ArgumentCaptor<Notice> captor = ArgumentCaptor.forClass(Notice.class);
        verify(noticeMapper).insert(captor.capture());
        Notice saved = captor.getValue();
        assertEquals("期末安排", saved.getTitle());
        assertEquals("<p>正文</p>", saved.getContent());
        assertEquals(1, saved.getIsPinned());
        assertEquals(900001L, saved.getCreatorId());
        verifyNoInteractions(noticeAttachmentMapper, fileMetaMapper);
    }

    @Test
    void createAttachmentMissing_throws() {
        NoticeDTO dto = dto("公告", "<p>正文</p>");
        NoticeAttachmentDTO att = new NoticeAttachmentDTO();
        att.setFileId("f_missing");
        dto.setAttachments(List.of(att));
        when(fileMetaMapper.selectById("f_missing")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> noticeService.create(dto));
        assertEquals("附件文件不存在", ex.getMessage());
    }

    @Test
    void createWithAttachments_usesFileMetaFields() {
        NoticeDTO dto = dto("公告", "<p>正文</p>");
        NoticeAttachmentDTO att = new NoticeAttachmentDTO();
        att.setFileId("f_abc12345");
        att.setFileName("前端伪造.txt");
        att.setType("image");
        att.setSize(999L);
        dto.setAttachments(List.of(att));
        when(fileMetaMapper.selectById("f_abc12345")).thenReturn(meta("f_abc12345"));
        doAnswer(inv -> {
            ((Notice) inv.getArgument(0)).setId(7L);
            return 1;
        }).when(noticeMapper).insert(any(Notice.class));

        assertEquals(7L, noticeService.create(dto));
        ArgumentCaptor<NoticeAttachment> captor = ArgumentCaptor.forClass(NoticeAttachment.class);
        verify(noticeAttachmentMapper).insert(captor.capture());
        NoticeAttachment saved = captor.getValue();
        assertEquals(7L, saved.getNoticeId());
        assertEquals("真实文件名.png", saved.getFileName());
        assertEquals("image", saved.getType());
        assertEquals(1024L, saved.getSize());
    }

    @Test
    void updateMissing_throws() {
        when(noticeMapper.selectById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.update(99L, dto("新标题", "<p>正文</p>")));
        assertEquals("公告不存在", ex.getMessage());
    }

    @Test
    void updateDeleted_throws() {
        when(noticeMapper.selectById(3L)).thenReturn(existing(3L, 1));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.update(3L, dto("新标题", null)));
        assertEquals("公告不存在", ex.getMessage());
    }

    @Test
    void updatePartialWithNullAttachments_keepsOldAttachments() {
        when(noticeMapper.selectById(3L)).thenReturn(existing(3L, 0));
        NoticeDTO dto = dto("  新标题  ", null);
        dto.setIsPinned(true);
        noticeService.update(3L, dto);

        ArgumentCaptor<Notice> captor = ArgumentCaptor.forClass(Notice.class);
        verify(noticeMapper).updateById(captor.capture());
        assertEquals("新标题", captor.getValue().getTitle());
        assertEquals("<p>旧正文</p>", captor.getValue().getContent());
        assertEquals(1, captor.getValue().getIsPinned());
        verify(noticeAttachmentMapper, never()).deleteByNoticeId(anyLong());
        verifyNoInteractions(noticeReadMapper);
    }

    @Test
    void updateEmptyAttachments_clearsOld() {
        when(noticeMapper.selectById(3L)).thenReturn(existing(3L, 0));
        NoticeDTO dto = dto(null, null);
        dto.setAttachments(Collections.emptyList());
        noticeService.update(3L, dto);

        verify(noticeAttachmentMapper).deleteByNoticeId(3L);
        verify(noticeAttachmentMapper, never()).insert(any());
        verify(noticeMapper).updateById(any());
    }

    @Test
    void deleteMissing_throws() {
        when(noticeMapper.selectById(8L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> noticeService.delete(8L));
        assertEquals("公告不存在", ex.getMessage());
        verify(noticeMapper, never()).logicDeleteById(anyLong());
    }

    @Test
    void deleteExisting_logicDeletes() {
        when(noticeMapper.selectById(8L)).thenReturn(existing(8L, 0));
        noticeService.delete(8L);
        verify(noticeMapper).logicDeleteById(8L);
        verifyNoInteractions(noticeReadMapper, noticeAttachmentMapper);
    }

    @Test
    void pinNullIsPinned_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.pin(8L, new NoticePinDTO()));
        assertEquals("isPinned 不能为空", ex.getMessage());
        verifyNoInteractions(noticeMapper);
    }

    @Test
    void pinUpdatesFlag() {
        when(noticeMapper.selectById(8L)).thenReturn(existing(8L, 0));
        NoticePinDTO dto = new NoticePinDTO();
        dto.setIsPinned(true);
        noticeService.pin(8L, dto);
        verify(noticeMapper).updatePin(8L, 1);
    }

    @Test
    void confirmMissing_throws() {
        when(noticeMapper.selectById(9L)).thenReturn(existing(9L, 1));
        BusinessException ex = assertThrows(BusinessException.class, () -> noticeService.confirm(9L));
        assertEquals("公告不存在", ex.getMessage());
        verifyNoInteractions(noticeReadMapper);
    }

    @Test
    void confirmInsertIgnore() {
        when(noticeMapper.selectById(9L)).thenReturn(existing(9L, 0));
        noticeService.confirm(9L);
        verify(noticeReadMapper).insertIgnore(9L, 900001L);
    }

    @Test
    void readersAllowsLogicDeletedNotice() {
        Notice deleted = existing(9L, 1);
        when(noticeMapper.selectById(9L)).thenReturn(deleted);
        NoticeReaderVO reader = new NoticeReaderVO();
        reader.setUserId(900001L);
        reader.setConfirmed(true);
        when(noticeReadMapper.selectReaders(9L, true)).thenReturn(List.of(reader));

        PageQuery q = new PageQuery();
        q.setPageNum(1);
        q.setPageSize(10);
        PageBean<NoticeReaderVO> result = noticeService.readers(9L, q, true);
        assertEquals(1, result.getTotal());
        assertEquals(900001L, result.getList().get(0).getUserId());
    }

    @Test
    void readersMissing_throws() {
        when(noticeMapper.selectById(9L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.readers(9L, new PageQuery(), null));
        assertEquals("公告不存在", ex.getMessage());
    }

    @Test
    void uploadInvalidType_throws() {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[]{1});
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.uploadAttachment(file, "zip"));
        assertEquals("附件类型只能是 image 或 attachment", ex.getMessage());
    }

    @Test
    void uploadEmptyFile_throws() {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[0]);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.uploadAttachment(file, "image"));
        assertEquals("文件不能为空", ex.getMessage());
    }

    @Test
    void uploadLongFileName_throws() {
        MockMultipartFile file = new MockMultipartFile("file", "a".repeat(256) + ".png",
                "image/png", new byte[]{1});
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.uploadAttachment(file, "image"));
        assertEquals("文件名不能超过 255 个字符", ex.getMessage());
    }

    @Test
    void uploadImageBadMagic_throws() {
        MockMultipartFile file = new MockMultipartFile("file", "fake.png", "image/png",
                "not-an-image".getBytes());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.uploadAttachment(file, "image"));
        assertEquals("仅支持 jpg / png / webp 图片", ex.getMessage());
    }

    @Test
    void uploadImageOversize_throws() {
        MockMultipartFile file = new MockMultipartFile("file", "big.png", "image/png",
                new byte[(int) (5L * 1024 * 1024) + 1]);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> noticeService.uploadAttachment(file, "image"));
        assertEquals("文件大小超过限制", ex.getMessage());
    }

    @Test
    void uploadPngSuccess_writesMetaAndReturnsVo() {
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile file = new MockMultipartFile("file", "截图.png", "image/png", png);

        NoticeAttachmentVO vo = noticeService.uploadAttachment(file, "image");
        assertTrue(vo.getFileId().startsWith("f_"));
        assertEquals("截图.png", vo.getFileName());
        assertEquals("image", vo.getType());
        assertEquals(png.length, vo.getSize());

        ArgumentCaptor<FileMeta> captor = ArgumentCaptor.forClass(FileMeta.class);
        verify(fileMetaMapper).insert(captor.capture());
        FileMeta saved = captor.getValue();
        assertEquals(vo.getFileId(), saved.getFileId());
        assertEquals("notice/" + vo.getFileId() + ".png", saved.getFilePath());
        assertNull(saved.getTaskId());
        assertEquals(900001L, saved.getUploaderId());
        assertTrue(tempDir.resolve(saved.getFilePath()).toFile().isFile());
    }

    @Test
    void uploadAttachmentSuccess_usesOriginalExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "说明.pdf", "application/pdf",
                "%PDF-1.7".getBytes());
        NoticeAttachmentVO vo = noticeService.uploadAttachment(file, "attachment");
        assertEquals("attachment", vo.getType());
        assertEquals("说明.pdf", vo.getFileName());
        ArgumentCaptor<FileMeta> captor = ArgumentCaptor.forClass(FileMeta.class);
        verify(fileMetaMapper).insert(captor.capture());
        assertEquals("notice/" + vo.getFileId() + ".pdf", captor.getValue().getFilePath());
    }

    @Test
    void pageNullQuery_returnsEmptyPageBean() {
        when(noticeMapper.selectPage(any(), eq(900001L))).thenReturn(new ArrayList<>());
        PageBean<NoticeVO> result = noticeService.page(null);
        assertEquals(0, result.getTotal());
        assertTrue(result.getList().isEmpty());
    }
}
