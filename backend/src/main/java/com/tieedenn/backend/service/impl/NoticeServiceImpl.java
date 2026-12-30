package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.HtmlSanitizer;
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
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.NoticeService;
import com.tieedenn.backend.vo.NoticeAttachmentVO;
import com.tieedenn.backend.vo.NoticeReaderVO;
import com.tieedenn.backend.vo.NoticeVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class NoticeServiceImpl implements NoticeService {
    private static final long IMAGE_MAX_SIZE = 5L * 1024 * 1024;
    private static final long ATTACHMENT_MAX_SIZE = 50L * 1024 * 1024;

    private final NoticeMapper noticeMapper;
    private final NoticeReadMapper noticeReadMapper;
    private final NoticeAttachmentMapper noticeAttachmentMapper;
    private final FileMetaMapper fileMetaMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    public NoticeServiceImpl(NoticeMapper noticeMapper,
                             NoticeReadMapper noticeReadMapper,
                             NoticeAttachmentMapper noticeAttachmentMapper,
                             FileMetaMapper fileMetaMapper) {
        this.noticeMapper = noticeMapper;
        this.noticeReadMapper = noticeReadMapper;
        this.noticeAttachmentMapper = noticeAttachmentMapper;
        this.fileMetaMapper = fileMetaMapper;
    }

    @Override
    public PageBean<NoticeVO> page(NoticeQueryDTO q) {
        NoticeQueryDTO query = q == null ? new NoticeQueryDTO() : q;
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<NoticeVO> list = noticeMapper.selectPage(query, UserContext.userId());
        long total = new PageInfo<>(list).getTotal();
        for (NoticeVO vo : list) {
            vo.setAttachments(noticeAttachmentMapper.selectByNoticeId(vo.getId()));
        }
        return PageBean.of(total, list);
    }

    @Override
    public Integer unreadCount() {
        return noticeMapper.countUnread(UserContext.userId());
    }

    @Override
    public NoticeVO detail(Long id) {
        NoticeVO vo = noticeMapper.selectDetail(id, UserContext.userId());
        if (vo == null) {
            throw new BusinessException("公告不存在");
        }
        vo.setAttachments(noticeAttachmentMapper.selectByNoticeId(vo.getId()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(NoticeDTO dto) {
        String title = requireTitle(dto == null ? null : dto.getTitle());
        String content = requireContent(dto == null ? null : dto.getContent());

        Notice notice = new Notice();
        notice.setTitle(title);
        notice.setContent(content);
        notice.setIsPinned(Boolean.TRUE.equals(dto.getIsPinned()) ? 1 : 0);
        notice.setCreatorId(UserContext.userId());
        noticeMapper.insert(notice);

        Long noticeId = notice.getId();
        bindAttachments(noticeId, dto.getAttachments());
        return noticeId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, NoticeDTO dto) {
        Notice notice = requireNotice(id);
        if (dto == null) {
            return;
        }
        if (dto.getTitle() != null) {
            notice.setTitle(requireTitle(dto.getTitle()));
        }
        if (dto.getContent() != null) {
            notice.setContent(requireContent(dto.getContent()));
        }
        if (dto.getIsPinned() != null) {
            notice.setIsPinned(dto.getIsPinned() ? 1 : 0);
        }
        if (dto.getAttachments() != null) {
            noticeAttachmentMapper.deleteByNoticeId(id);
            bindAttachments(id, dto.getAttachments());
        }
        noticeMapper.updateById(notice);
    }

    @Override
    public void delete(Long id) {
        requireNotice(id);
        noticeMapper.logicDeleteById(id);
    }

    @Override
    public void pin(Long id, NoticePinDTO dto) {
        if (dto == null || dto.getIsPinned() == null) {
            throw new BusinessException("isPinned 不能为空");
        }
        requireNotice(id);
        noticeMapper.updatePin(id, dto.getIsPinned() ? 1 : 0);
    }

    @Override
    public void confirm(Long id) {
        requireNotice(id);
        noticeReadMapper.insertIgnore(id, UserContext.userId());
    }

    @Override
    public PageBean<NoticeReaderVO> readers(Long id, PageQuery q, Boolean confirmed) {
        if (noticeMapper.selectById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        PageQuery query = q == null ? new PageQuery() : q;
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<NoticeReaderVO> list = noticeReadMapper.selectReaders(id, confirmed);
        long total = new PageInfo<>(list).getTotal();
        return PageBean.of(total, list);
    }

    @Override
    public NoticeAttachmentVO uploadAttachment(MultipartFile file, String type) {
        if (!"image".equals(type) && !"attachment".equals(type)) {
            throw new BusinessException("附件类型只能是 image 或 attachment");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().trim();
        if (originalName.length() > 255) {
            throw new BusinessException("文件名不能超过 255 个字符");
        }
        long limit = "image".equals(type) ? IMAGE_MAX_SIZE : ATTACHMENT_MAX_SIZE;
        if (file.getSize() > limit) {
            throw new BusinessException("文件大小超过限制");
        }
        String ext = "image".equals(type) ? detectImageExt(file) : attachmentExt(originalName);

        String fileId = "f_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Path base = Paths.get(uploadPath).toAbsolutePath().normalize();
        String relativePath = "notice/" + fileId + "." + ext;
        Path target = base.resolve(relativePath).normalize();
        if (!target.startsWith(base)) {
            throw new BusinessException("文件路径非法");
        }
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败");
        }

        FileMeta meta = new FileMeta();
        meta.setFileId(fileId);
        meta.setFileName(originalName.isEmpty() ? fileId + "." + ext : originalName);
        meta.setFilePath(relativePath);
        meta.setSize(file.getSize());
        meta.setType(type);
        meta.setTaskId(null);
        meta.setUploaderId(UserContext.userId());
        fileMetaMapper.insert(meta);

        NoticeAttachmentVO vo = new NoticeAttachmentVO();
        vo.setFileId(fileId);
        vo.setFileName(meta.getFileName());
        vo.setType(type);
        vo.setSize(file.getSize());
        return vo;
    }

    private Notice requireNotice(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null || Integer.valueOf(1).equals(notice.getDeleted())) {
            throw new BusinessException("公告不存在");
        }
        return notice;
    }

    private String requireTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException("标题不能为空");
        }
        String trimmed = title.trim();
        if (trimmed.length() > 200) {
            throw new BusinessException("标题不能超过 200 个字符");
        }
        return trimmed;
    }

    private String requireContent(String html) {
        String clean = HtmlSanitizer.sanitize(html);
        if (!HtmlSanitizer.hasText(clean)) {
            throw new BusinessException("公告正文不能为空");
        }
        return clean;
    }

    private void bindAttachments(Long noticeId, List<NoticeAttachmentDTO> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return;
        }
        for (NoticeAttachmentDTO item : attachments) {
            if (item == null || item.getFileId() == null || item.getFileId().isBlank()) {
                throw new BusinessException("附件文件不存在");
            }
            FileMeta meta = fileMetaMapper.selectById(item.getFileId());
            if (meta == null) {
                throw new BusinessException("附件文件不存在");
            }
            NoticeAttachment entity = new NoticeAttachment();
            entity.setNoticeId(noticeId);
            entity.setFileId(meta.getFileId());
            entity.setFileName(meta.getFileName());
            entity.setType(meta.getType());
            entity.setSize(meta.getSize());
            noticeAttachmentMapper.insert(entity);
        }
    }

    private String attachmentExt(String originalName) {
        int dot = originalName.lastIndexOf('.');
        if (dot < 0 || dot == originalName.length() - 1) {
            return "bin";
        }
        String ext = originalName.substring(dot + 1);
        return ext.matches("[A-Za-z0-9]{1,10}") ? ext : "bin";
    }

    private String detectImageExt(MultipartFile file) {
        byte[] head = readHead(file, 12);
        if (head.length >= 3
                && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (head.length >= 4
                && (head[0] & 0xFF) == 0x89 && (head[1] & 0xFF) == 0x50
                && (head[2] & 0xFF) == 0x4E && (head[3] & 0xFF) == 0x47) {
            return "png";
        }
        if (head.length >= 12
                && (head[0] & 0xFF) == 'R' && (head[1] & 0xFF) == 'I'
                && (head[2] & 0xFF) == 'F' && (head[3] & 0xFF) == 'F'
                && (head[8] & 0xFF) == 'W' && (head[9] & 0xFF) == 'E'
                && (head[10] & 0xFF) == 'B' && (head[11] & 0xFF) == 'P') {
            return "webp";
        }
        throw new BusinessException("仅支持 jpg / png / webp 图片");
    }

    private byte[] readHead(MultipartFile file, int len) {
        byte[] buf = new byte[len];
        try (InputStream in = file.getInputStream()) {
            int read = 0;
            while (read < len) {
                int n = in.read(buf, read, len - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
            return read == len ? buf : Arrays.copyOf(buf, read);
        } catch (IOException e) {
            throw new BusinessException("文件读取失败");
        }
    }
}
