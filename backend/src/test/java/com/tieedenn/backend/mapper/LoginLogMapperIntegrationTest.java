package com.tieedenn.backend.mapper;

import com.github.pagehelper.PageHelper;
import com.tieedenn.backend.dto.LoginLogQueryDTO;
import com.tieedenn.backend.entity.LoginLog;
import com.tieedenn.backend.vo.LoginLogVO;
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
class LoginLogMapperIntegrationTest {

    @Autowired
    LoginLogMapper loginLogMapper;

    private LoginLog record(String username, String type, boolean success) {
        LoginLog log = new LoginLog();
        log.setUserId(success ? 1L : null);
        log.setUsername(username);
        log.setRealName(success ? "管理员" : null);
        log.setRole(success ? "admin" : null);
        log.setType(type);
        log.setSuccess(success);
        log.setMsg(success ? "success" : "账号或密码错误");
        log.setIp("10.1.1.1");
        return log;
    }

    @Test
    void insertAndSelectPage_withFilters() {
        assertTrue(loginLogMapper.insert(record("log_it_user", "login", true)) > 0);
        assertTrue(loginLogMapper.insert(record("log_it_user", "login", false)) > 0);
        assertTrue(loginLogMapper.insert(record("log_it_user", "logout", true)) > 0);

        LoginLogQueryDTO q = new LoginLogQueryDTO();
        q.setKeyword("log_it_user");
        q.setType("login");
        q.setSuccess(false);
        PageHelper.startPage(1, 10);
        List<LoginLogVO> failed = loginLogMapper.selectPage(q);
        assertEquals(1, failed.size());
        assertEquals("log_it_user", failed.get(0).getUsername());
        assertNull(failed.get(0).getUserId());
        assertFalse(failed.get(0).getSuccess());
        assertEquals("账号或密码错误", failed.get(0).getMsg());
        assertEquals("10.1.1.1", failed.get(0).getIp());

        LoginLogQueryDTO all = new LoginLogQueryDTO();
        all.setKeyword("log_it_user");
        PageHelper.startPage(1, 10);
        assertEquals(3, loginLogMapper.selectPage(all).size());
    }
}
