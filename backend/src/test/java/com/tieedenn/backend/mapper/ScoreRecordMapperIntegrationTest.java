package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.ScoreRecord;
import com.tieedenn.backend.vo.ScoreRecordVO;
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
class ScoreRecordMapperIntegrationTest {

    @Autowired
    ScoreRecordMapper scoreRecordMapper;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM score_record");
    }

    private ScoreRecord record(Long raterId, double avg) {
        ScoreRecord r = new ScoreRecord();
        r.setWorkId(201L);
        r.setRaterId(raterId);
        r.setUiUx(4);
        r.setCodeQuality(4);
        r.setCompleteness(4);
        r.setInnovation(4);
        r.setAvgScore(avg);
        return r;
    }

    @Test
    void insertSelectUpdateAvgAndDelete() {
        assertNull(scoreRecordMapper.selectAvgScoreByWorkId(201L));

        assertEquals(1, scoreRecordMapper.insert(record(6L, 80.0)));
        assertEquals(1, scoreRecordMapper.insert(record(7L, 90.0)));

        ScoreRecord first = scoreRecordMapper.selectByWorkAndRater(201L, 6L);
        assertNotNull(first);
        assertNotNull(first.getId());
        assertEquals(80.0, first.getAvgScore());

        List<ScoreRecordVO> details = scoreRecordMapper.selectVOByWorkId(201L);
        assertEquals(2, details.size());
        assertNotNull(details.get(0).getRaterName());
        assertEquals(6L, details.get(0).getRaterId());

        assertEquals(85.0, scoreRecordMapper.selectAvgScoreByWorkId(201L), 0.001);

        first.setAvgScore(100.0);
        first.setCreateTime(LocalDateTime.now());
        assertEquals(1, scoreRecordMapper.update(first));
        assertEquals(100.0, scoreRecordMapper.selectByWorkAndRater(201L, 6L).getAvgScore());
        assertEquals(95.0, scoreRecordMapper.selectAvgScoreByWorkId(201L), 0.001);

        assertEquals(2, scoreRecordMapper.deleteByWorkId(201L));
        assertNull(scoreRecordMapper.selectAvgScoreByWorkId(201L));
    }
}
