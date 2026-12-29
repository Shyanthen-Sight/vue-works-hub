package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.mapper.FileMetaMapper;
import com.tieedenn.backend.mapper.TaskMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class FileServiceImplTest {

    @Mock
    FileMetaMapper fileMetaMapper;

    @Mock
    TaskMapper taskMapper;

    @InjectMocks
    FileServiceImpl fileService;

    private MultipartFile mockFile(long size, String fileName) {
        MultipartFile file = mock(MultipartFile.class);
        lenient().when(file.isEmpty()).thenReturn(size == 0);
        lenient().when(file.getSize()).thenReturn(size);
        lenient().when(file.getOriginalFilename()).thenReturn(fileName);
        return file;
    }

    @Test
    void uploadInvalidType_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(mockFile(10, "a.zip"), "pdf", 1L));
        assertEquals("上传类型只能是 zip 或 image", ex.getMessage());
        verifyNoInteractions(taskMapper, fileMetaMapper);
    }

    @Test
    void uploadEmptyFile_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(mockFile(0, "a.zip"), "zip", 1L));
        assertEquals("文件不能为空", ex.getMessage());
    }

    @Test
    void uploadTooLongFileName_throws() {
        MultipartFile file = mockFile(10, "a".repeat(256));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(file, "zip", 1L));
        assertEquals("文件名不能超过 255 个字符", ex.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void uploadMissingTask_throws() {
        when(taskMapper.selectById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(mockFile(10, "a.zip"), "zip", 99L));
        assertEquals("任务不存在", ex.getMessage());
    }

    @Test
    void uploadClosedTask_throws() {
        Task task = new Task();
        task.setStatus("closed");
        when(taskMapper.selectById(1L)).thenReturn(task);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(mockFile(10, "a.zip"), "zip", 1L));
        assertEquals("任务已截止", ex.getMessage());
    }

    @Test
    void uploadPastDeadline_throws() {
        Task task = new Task();
        task.setStatus("open");
        task.setDeadline(LocalDateTime.now().minusMinutes(1));
        when(taskMapper.selectById(1L)).thenReturn(task);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(mockFile(10, "a.zip"), "zip", 1L));
        assertEquals("任务已截止", ex.getMessage());
    }

    @Test
    void uploadZipOver50MB_throws() {
        Task task = new Task();
        task.setStatus("open");
        when(taskMapper.selectById(1L)).thenReturn(task);
        MultipartFile file = mockFile(50L * 1024 * 1024 + 1, "big.zip");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(file, "zip", 1L));
        assertEquals("文件大小超过限制", ex.getMessage());
    }

    @Test
    void uploadImageOver5MB_throws() {
        Task task = new Task();
        task.setStatus("open");
        when(taskMapper.selectById(1L)).thenReturn(task);
        MultipartFile file = mockFile(5L * 1024 * 1024 + 1, "big.png");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> fileService.upload(file, "image", 1L));
        assertEquals("文件大小超过限制", ex.getMessage());
    }
}
