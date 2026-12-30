package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.WorkQueryDTO;
import com.tieedenn.backend.entity.Work;
import com.tieedenn.backend.vo.TagVO;
import com.tieedenn.backend.vo.WorkVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
class WorkMapperIntegrationTest {

    @Autowired
    WorkMapper workMapper;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM work_like");
        jdbc.update("DELETE FROM work_tag");
        jdbc.update("DELETE FROM score_record");
        jdbc.update("DELETE FROM work");
        jdbc.update("DELETE FROM task");
        jdbc.update("DELETE FROM category");
        jdbc.update("DELETE FROM tag");
    }

    private void seed() {
        jdbc.update("INSERT INTO category (id, name, parent_id) VALUES (10,'前端',0),(11,'Vue',10)");
        jdbc.update("INSERT INTO tag (id, name) VALUES (1,'Java'),(2,'Vue')");
        jdbc.update("INSERT INTO task (id, title, status) VALUES (101,'作业一','open')");
        jdbc.update("INSERT INTO work (id, task_id, title, student_id, category_id, status, avg_score, view_count, like_count) "
                + "VALUES (201,101,'作品甲',6,11,'passed',90,5,1),(202,101,'作品乙',7,10,'pending',60,2,0)");
        jdbc.update("INSERT INTO work_tag (work_id, tag_id) VALUES (201,1),(201,2),(202,1)");
        jdbc.update("INSERT INTO work_like (work_id, user_id) VALUES (201,6)");
    }

    @Test
    void selectPage_parentCategoryTagsScoreStatusAndLiked() {
        seed();
        WorkQueryDTO q = new WorkQueryDTO();
        q.setTaskId(101L);
        q.setCategoryId(10L);
        q.setMinScore(80.0);
        List<WorkVO> list = workMapper.selectPage(q, Arrays.asList("passed"),
                Arrays.asList(1, 2), 2, "w.avg_score", "desc", 6L);

        assertEquals(1, list.size());
        WorkVO vo = list.get(0);
        assertEquals(201L, vo.getId());
        assertEquals("作业一", vo.getTaskTitle());
        assertNotNull(vo.getStudentName());
        assertTrue(vo.getLiked());

        List<WorkVO> otherUser = workMapper.selectPage(q, Arrays.asList("passed"),
                Arrays.asList(1, 2), 2, "w.avg_score", "desc", 7L);
        assertEquals(1, otherUser.size());
        assertFalse(otherUser.get(0).getLiked());
    }

    @Test
    void selectVOById_tagsAndCounters() {
        seed();
        WorkVO vo = workMapper.selectVOById(201L, 6L);
        assertEquals("作品甲", vo.getTitle());
        assertTrue(vo.getLiked());

        List<TagVO> tags = workMapper.selectTagsByWorkId(201L);
        assertEquals(2, tags.size());
        assertEquals("Java", tags.get(0).getName());

        Work byStudent = workMapper.selectByStudentAndTask(6L, 101L);
        assertNotNull(byStudent);
        assertEquals(201L, byStudent.getId());

        assertEquals(1, workMapper.increaseViewCount(201L));
        assertEquals(1, workMapper.increaseLikeCount(201L));
        assertEquals(6, workMapper.selectViewCount(201L));
        assertEquals(2, workMapper.selectLikeCount(201L));

        assertEquals(1, workMapper.decreaseLikeCount(201L));
        assertEquals(1, workMapper.decreaseLikeCount(201L));
        assertEquals(1, workMapper.decreaseLikeCount(201L));
        assertEquals(0, workMapper.selectLikeCount(201L));
    }

    @Test
    void dashboardQueries() {
        seed();
        assertEquals(2, workMapper.countAll());
        assertEquals(1, workMapper.countByStatuses(Arrays.asList("passed", "excellent")));

        List<Map<String, Object>> byCategory = workMapper.countByCategory();
        assertEquals(2, byCategory.size());
        assertTrue(byCategory.stream().anyMatch(m -> "Vue".equals(m.get("name"))
                && ((Number) m.get("value")).intValue() == 1));

        List<Map<String, Object>> hot = workMapper.selectHotRanking(1);
        assertEquals(1, hot.size());
        assertEquals(201L, ((Number) hot.get(0).get("workId")).longValue());
        assertEquals(5, ((Number) hot.get(0).get("viewCount")).intValue());

        assertFalse(workMapper.countMonthly().isEmpty());
    }
}
