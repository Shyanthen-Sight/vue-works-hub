package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.TaskDTO;
import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.mapper.TaskMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.vo.TaskVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    TaskMapper taskMapper;

    @InjectMocks
    TaskServiceImpl taskService;

    @BeforeEach
    void setUp() {
        UserContext.set(new TokenStore.Entry(900001L, "900001", "管理员", "admin",
                System.currentTimeMillis() + 24 * 60 * 60 * 1000L));
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
        PageHelper.clearPage();
    }

    private TaskDTO dto(String title, LocalDateTime deadline, String status) {
        TaskDTO dto = new TaskDTO();
        dto.setTitle(title);
        dto.setDeadline(deadline);
        dto.setStatus(status);
        return dto;
    }

    @Test
    void createBlankTitle_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> taskService.create(dto("   ", LocalDateTime.now().plusDays(1), null)));
        assertEquals("任务标题不能为空", ex.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void createTooLongTitle_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> taskService.create(dto("a".repeat(201), LocalDateTime.now().plusDays(1), null)));
        assertEquals("任务标题不能超过 200 个字符", ex.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void createMissingDeadline_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> taskService.create(dto("期中作品提交", null, null)));
        assertEquals("截止时间不能为空", ex.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void createInvalidStatus_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> taskService.create(dto("期中作品提交", LocalDateTime.now().plusDays(1), "draft")));
        assertEquals("任务状态只能是 open 或 closed", ex.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void createFutureDeadline_defaultsToOpen() {
        LocalDateTime deadline = LocalDateTime.now().plusDays(7);
        taskService.create(dto("  期中作品提交  ", deadline, null));

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).insert(captor.capture());
        Task saved = captor.getValue();
        assertEquals("期中作品提交", saved.getTitle());
        assertEquals("open", saved.getStatus());
        assertEquals(deadline, saved.getDeadline());
        assertEquals(900001L, saved.getCreatorId());
    }

    @Test
    void createPastDeadline_defaultsToClosed() {
        taskService.create(dto("过期任务", LocalDateTime.now().minusDays(1), null));

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskMapper).insert(captor.capture());
        assertEquals("closed", captor.getValue().getStatus());
    }

    @Test
    void detailMissing_throws() {
        when(taskMapper.selectVOById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> taskService.detail(99L));
        assertEquals("任务不存在", ex.getMessage());
    }

    @Test
    void deleteWithWorks_throwsAndDoesNotDelete() {
        Task task = new Task();
        task.setId(1L);
        when(taskMapper.selectById(1L)).thenReturn(task);
        when(taskMapper.countWorks(1L)).thenReturn(2);

        BusinessException ex = assertThrows(BusinessException.class, () -> taskService.delete(1L));
        assertEquals("该任务下已有作品，不可删除", ex.getMessage());
        verify(taskMapper, never()).deleteById(anyLong());
    }

    @Test
    void pageEmptyResult_returnsEmptyPageBean() {
        when(taskMapper.selectPage(any(), any(), eq("desc"))).thenReturn(Collections.emptyList());
        assertNotNull(taskService.page(null));
        assertEquals(0, taskService.page(null).getList().size());
    }
}
