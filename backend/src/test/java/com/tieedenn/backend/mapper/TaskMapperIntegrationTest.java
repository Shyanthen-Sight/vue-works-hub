package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.vo.TaskVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
class TaskMapperIntegrationTest {

    @Autowired
    TaskMapper taskMapper;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM work");
        jdbc.update("DELETE FROM task");
    }

    @Test
    void selectPage_infersClosedByDeadline_andCountsWorks() {
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("INSERT INTO task (id, title, deadline, creator_id, status) VALUES (?,?,?,?,'open')",
                101L, "过期任务", now.minusDays(1), 1L);
        jdbc.update("INSERT INTO task (id, title, deadline, creator_id, status) VALUES (?,?,?,?,'open')",
                102L, "进行中任务", now.plusDays(1), 1L);
        jdbc.update("INSERT INTO work (id, task_id, title, student_id, status) VALUES (?,?,?,?,'pending')",
                201L, 101L, "作品一", 6L);

        List<TaskVO> closed = taskMapper.selectPage("closed", null, "desc");
        assertEquals(1, closed.size());
        assertEquals("过期任务", closed.get(0).getTitle());
        assertEquals(1, closed.get(0).getWorkCount());
        assertEquals(1L, closed.get(0).getCreatorId());
        assertNotNull(closed.get(0).getCreatorName());

        List<TaskVO> open = taskMapper.selectPage("open", null, "desc");
        assertEquals(1, open.size());
        assertEquals("进行中任务", open.get(0).getTitle());
        assertEquals(0, open.get(0).getWorkCount());
    }

    @Test
    void selectPage_keywordAndSortOrder() {
        jdbc.update("INSERT INTO task (id, title, status, create_time) VALUES (?,?,'open',?)",
                101L, "第一次作业", LocalDateTime.now().minusDays(2));
        jdbc.update("INSERT INTO task (id, title, status, create_time) VALUES (?,?,'open',?)",
                102L, "第二次作业", LocalDateTime.now().minusDays(1));

        List<TaskVO> desc = taskMapper.selectPage(null, "作业", "desc");
        assertEquals(2, desc.size());
        assertEquals(102L, desc.get(0).getId());
        assertEquals("第二次作业", desc.get(0).getTitle());

        List<TaskVO> asc = taskMapper.selectPage(null, "第二次", "asc");
        assertEquals(1, asc.size());
        assertEquals(102L, asc.get(0).getId());
    }

    @Test
    void insertUpdateAndDelete() {
        Task task = new Task();
        task.setTitle("新增任务");
        task.setDescription("要求");
        task.setDeadline(LocalDateTime.now().plusDays(3));
        task.setCreatorId(1L);
        task.setStatus("open");
        assertEquals(1, taskMapper.insert(task));
        assertNotNull(task.getId());

        assertEquals("新增任务", taskMapper.selectVOById(task.getId()).getTitle());
        assertEquals(1L, taskMapper.selectById(task.getId()).getCreatorId());

        task.setTitle("改后标题");
        task.setStatus("closed");
        assertEquals(1, taskMapper.update(task));
        assertEquals("改后标题", taskMapper.selectById(task.getId()).getTitle());
        assertEquals("closed", taskMapper.selectVOById(task.getId()).getStatus());

        assertEquals(1, taskMapper.deleteById(task.getId()));
        assertNull(taskMapper.selectById(task.getId()));
    }
}
