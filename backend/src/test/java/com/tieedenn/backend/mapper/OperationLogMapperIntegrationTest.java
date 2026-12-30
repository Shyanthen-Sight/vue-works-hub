package com.tieedenn.backend.mapper;

import com.github.pagehelper.PageHelper;
import com.tieedenn.backend.dto.OperationLogQueryDTO;
import com.tieedenn.backend.entity.OperationLog;
import com.tieedenn.backend.vo.OperationLogVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
class OperationLogMapperIntegrationTest {

    @Autowired
    OperationLogMapper operationLogMapper;

    private OperationLog record(String module, String method, boolean success) {
        OperationLog log = new OperationLog();
        log.setUserId(1L);
        log.setUsername("900001");
        log.setRealName("管理员");
        log.setRole("admin");
        log.setModule(module);
        log.setAction("操作日志集成测试");
        log.setMethod(method);
        log.setUri("/api/logs/it");
        log.setParams("{\"title\":\"日志\"}");
        log.setSuccess(success);
        log.setCode(success ? 1 : 0);
        log.setMsg(success ? "success" : "公告不存在");
        log.setHttpStatus(200);
        log.setDurationMs(12L);
        log.setIp("10.2.2.2");
        return log;
    }

    @Test
    void insertAndSelectPage_withFilters() {
        assertTrue(operationLogMapper.insert(record("公告", "POST", true)) > 0);
        assertTrue(operationLogMapper.insert(record("公告", "DELETE", false)) > 0);
        assertTrue(operationLogMapper.insert(record("任务", "POST", true)) > 0);

        OperationLogQueryDTO q = new OperationLogQueryDTO();
        q.setKeyword("操作日志集成测试");
        q.setModule("公告");
        q.setMethod("DELETE");
        q.setSuccess(false);
        PageHelper.startPage(1, 10);
        List<OperationLogVO> list = operationLogMapper.selectPage(q);
        assertEquals(1, list.size());
        assertEquals("公告", list.get(0).getModule());
        assertEquals("DELETE", list.get(0).getMethod());
        assertEquals(0, list.get(0).getCode());
        assertEquals("公告不存在", list.get(0).getMsg());
        assertEquals("{\"title\":\"日志\"}", list.get(0).getParams());
        assertEquals(12L, list.get(0).getDurationMs());

        OperationLogQueryDTO all = new OperationLogQueryDTO();
        all.setKeyword("操作日志集成测试");
        PageHelper.startPage(1, 10);
        assertEquals(3, operationLogMapper.selectPage(all).size());
    }
}
