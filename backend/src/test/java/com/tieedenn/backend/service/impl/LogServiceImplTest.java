package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.LoginLogQueryDTO;
import com.tieedenn.backend.dto.OperationLogQueryDTO;
import com.tieedenn.backend.mapper.LoginLogMapper;
import com.tieedenn.backend.mapper.OperationLogMapper;
import com.tieedenn.backend.vo.LoginLogVO;
import com.tieedenn.backend.vo.OperationLogVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogServiceImplTest {

    @Mock
    LoginLogMapper loginLogMapper;

    @Mock
    OperationLogMapper operationLogMapper;

    @InjectMocks
    LogServiceImpl logService;

    @AfterEach
    void tearDown() {
        PageHelper.clearPage();
    }

    @Test
    void loginPage_returnsPage() {
        LoginLogVO vo = new LoginLogVO();
        vo.setId(1L);
        vo.setUsername("900001");
        when(loginLogMapper.selectPage(any())).thenReturn(List.of(vo));

        PageBean<LoginLogVO> result = logService.loginPage(null);

        assertEquals(1, result.getTotal());
        assertEquals("900001", result.getList().get(0).getUsername());
    }

    @Test
    void loginPageIllegalType_throws() {
        LoginLogQueryDTO q = new LoginLogQueryDTO();
        q.setType("register");
        BusinessException ex = assertThrows(BusinessException.class, () -> logService.loginPage(q));
        assertEquals("type 只能是 login 或 logout", ex.getMessage());
        verifyNoInteractions(loginLogMapper);
    }

    @Test
    void loginPageTrimKeyword() {
        LoginLogQueryDTO q = new LoginLogQueryDTO();
        q.setKeyword("  9000  ");
        q.setType(" login ");
        when(loginLogMapper.selectPage(q)).thenReturn(List.of());

        logService.loginPage(q);

        assertEquals("9000", q.getKeyword());
        assertEquals("login", q.getType());
    }

    @Test
    void operationPage_returnsPage() {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(2L);
        vo.setModule("公告");
        when(operationLogMapper.selectPage(any())).thenReturn(List.of(vo));

        PageBean<OperationLogVO> result = logService.operationPage(null);

        assertEquals(1, result.getTotal());
        assertEquals("公告", result.getList().get(0).getModule());
    }

    @Test
    void operationPageIllegalMethod_throws() {
        OperationLogQueryDTO q = new OperationLogQueryDTO();
        q.setMethod("GET");
        BusinessException ex = assertThrows(BusinessException.class, () -> logService.operationPage(q));
        assertEquals("method 只能是 POST / PUT / DELETE", ex.getMessage());
        verifyNoInteractions(operationLogMapper);
    }

    @Test
    void operationPageIllegalModule_throws() {
        OperationLogQueryDTO q = new OperationLogQueryDTO();
        q.setModule("未知模块");
        BusinessException ex = assertThrows(BusinessException.class, () -> logService.operationPage(q));
        assertEquals("module 取值非法", ex.getMessage());
        verifyNoInteractions(operationLogMapper);
    }

    @Test
    void operationPageTrimFilters() {
        OperationLogQueryDTO q = new OperationLogQueryDTO();
        q.setModule(" 公告 ");
        q.setMethod(" POST ");
        q.setStartTime(" 2026-12-01 00:00:00 ");
        when(operationLogMapper.selectPage(q)).thenReturn(List.of());

        logService.operationPage(q);

        assertEquals("公告", q.getModule());
        assertEquals("POST", q.getMethod());
        assertEquals("2026-12-01 00:00:00", q.getStartTime());
    }
}
