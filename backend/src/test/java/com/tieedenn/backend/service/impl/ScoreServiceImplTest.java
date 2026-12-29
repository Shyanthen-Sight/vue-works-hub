package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.ScoreDTO;
import com.tieedenn.backend.dto.ScoreUpdateDTO;
import com.tieedenn.backend.entity.ScoreRecord;
import com.tieedenn.backend.entity.Work;
import com.tieedenn.backend.mapper.ScoreRecordMapper;
import com.tieedenn.backend.mapper.WorkMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.vo.ScoreSummaryVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScoreServiceImplTest {

    @Mock
    ScoreRecordMapper scoreRecordMapper;

    @Mock
    WorkMapper workMapper;

    @InjectMocks
    ScoreServiceImpl scoreService;

    @BeforeEach
    void setUp() {
        UserContext.set(new TokenStore.Entry(900001L, "900001", "管理员", "admin",
                System.currentTimeMillis() + 24 * 60 * 60 * 1000L));
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    private ScoreDTO scoreDto(Integer ui, Integer code, Integer complete, Integer innovation) {
        ScoreDTO dto = new ScoreDTO();
        dto.setWorkId(10L);
        dto.setUiUx(ui);
        dto.setCodeQuality(code);
        dto.setCompleteness(complete);
        dto.setInnovation(innovation);
        return dto;
    }

    @Test
    void submitSuccess_calculatesAvgAndRefreshesWorkScore() {
        when(workMapper.selectById(10L)).thenReturn(new Work());
        when(scoreRecordMapper.selectByWorkAndRater(10L, 900001L)).thenReturn(null);
        when(scoreRecordMapper.selectAvgScoreByWorkId(10L)).thenReturn(4.5);

        Double avg = scoreService.submit(scoreDto(4, 5, 4, 5));

        assertEquals(4.5, avg);
        ArgumentCaptor<ScoreRecord> captor = ArgumentCaptor.forClass(ScoreRecord.class);
        verify(scoreRecordMapper).insert(captor.capture());
        assertEquals(4.5, captor.getValue().getAvgScore());
        assertEquals(900001L, captor.getValue().getRaterId());
        verify(workMapper).updateAvgScore(10L, 4.5);
    }

    @Test
    void submitMissingWork_throws() {
        when(workMapper.selectById(10L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> scoreService.submit(scoreDto(4, 4, 4, 4)));
        assertEquals("作品不存在", ex.getMessage());
        verifyNoInteractions(scoreRecordMapper);
    }

    @Test
    void submitOutOfRangeScore_throws() {
        when(workMapper.selectById(10L)).thenReturn(new Work());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> scoreService.submit(scoreDto(4, 6, 4, 4)));
        assertEquals("评分须为 1~5 的整数", ex.getMessage());
        verify(scoreRecordMapper, never()).insert(any());
    }

    @Test
    void submitNullScore_throws() {
        when(workMapper.selectById(10L)).thenReturn(new Work());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> scoreService.submit(scoreDto(4, null, 4, 4)));
        assertEquals("评分须为 1~5 的整数", ex.getMessage());
        verify(scoreRecordMapper, never()).insert(any());
    }

    @Test
    void submitDuplicate_throws() {
        when(workMapper.selectById(10L)).thenReturn(new Work());
        when(scoreRecordMapper.selectByWorkAndRater(10L, 900001L)).thenReturn(new ScoreRecord());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> scoreService.submit(scoreDto(5, 5, 5, 5)));
        assertEquals("您已评过该作品，请使用改分接口", ex.getMessage());
        verify(scoreRecordMapper, never()).insert(any());
    }

    @Test
    void updateWithoutExistingRecord_throws() {
        when(workMapper.selectById(10L)).thenReturn(new Work());
        when(scoreRecordMapper.selectByWorkAndRater(10L, 900001L)).thenReturn(null);

        ScoreUpdateDTO dto = new ScoreUpdateDTO();
        dto.setUiUx(3);
        dto.setCodeQuality(3);
        dto.setCompleteness(3);
        dto.setInnovation(3);

        BusinessException ex = assertThrows(BusinessException.class, () -> scoreService.update(10L, dto));
        assertEquals("尚未对该作品评分，无法改分", ex.getMessage());
    }

    @Test
    void summaryWithoutScores_returnsZeroAndEmptyList() {
        when(workMapper.selectById(10L)).thenReturn(new Work());
        when(scoreRecordMapper.selectVOByWorkId(10L)).thenReturn(Collections.emptyList());

        ScoreSummaryVO vo = scoreService.summary(10L);

        assertEquals(10L, vo.getWorkId());
        assertEquals(0.0, vo.getAvgScore());
        assertEquals(0, vo.getScoreCount());
        assertNotNull(vo.getRecords());
        assertTrue(vo.getRecords().isEmpty());
        verify(scoreRecordMapper, never()).selectAvgScoreByWorkId(anyLong());
    }
}
