package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.entity.LoginLog;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.LoginLogMapper;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.vo.LoginUserVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    UserMapper userMapper;

    @Mock
    TokenStore tokenStore;

    @Mock
    LoginLogMapper loginLogMapper;

    @InjectMocks
    AuthServiceImpl authService;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    private User user(String rawPassword) {
        User u = new User();
        u.setId(900001L);
        u.setUsername("900001");
        u.setPassword(new BCryptPasswordEncoder().encode(rawPassword));
        u.setRealName("管理员");
        u.setRole("admin");
        return u;
    }

    private LoginDTO loginDto(String username, String password) {
        LoginDTO dto = new LoginDTO();
        dto.setUsername(username);
        dto.setPassword(password);
        return dto;
    }

    private MockHttpServletRequest request() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("10.0.0.1");
        return req;
    }

    @Test
    void loginSuccess_returnsTokenAndWritesSuccessLog() {
        when(userMapper.selectByUsername("900001")).thenReturn(user("000001"));
        when(tokenStore.issue(900001L, "900001", "管理员", "admin")).thenReturn("test-token");

        LoginUserVO vo = authService.login(loginDto("900001", "000001"), request());

        assertEquals("test-token", vo.getToken());
        assertEquals(900001L, vo.getUserId());
        assertEquals("900001", vo.getUsername());
        assertEquals("管理员", vo.getRealName());
        assertEquals("admin", vo.getRole());
        verify(tokenStore).issue(900001L, "900001", "管理员", "admin");
        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(loginLogMapper).insert(captor.capture());
        LoginLog log = captor.getValue();
        assertEquals(900001L, log.getUserId());
        assertEquals("900001", log.getUsername());
        assertEquals("管理员", log.getRealName());
        assertEquals("admin", log.getRole());
        assertEquals("login", log.getType());
        assertTrue(log.getSuccess());
        assertEquals("success", log.getMsg());
        assertEquals("10.0.0.1", log.getIp());
    }

    @Test
    void loginBlankInput_throwsAndWritesFailedLog() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(loginDto("  ", "000001"), request()));
        assertEquals("账号或密码错误", ex.getMessage());
        verifyNoInteractions(userMapper, tokenStore);
        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(loginLogMapper).insert(captor.capture());
        LoginLog log = captor.getValue();
        assertNull(log.getUserId());
        assertNull(log.getRealName());
        assertNull(log.getRole());
        assertEquals("", log.getUsername());
        assertEquals("login", log.getType());
        assertFalse(log.getSuccess());
        assertEquals("账号或密码错误", log.getMsg());
    }

    @Test
    void loginUnknownUser_throwsAndWritesFailedLog() {
        when(userMapper.selectByUsername("nobody")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(loginDto("nobody", "123456"), request()));
        assertEquals("账号或密码错误", ex.getMessage());
        verifyNoInteractions(tokenStore);
        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(loginLogMapper).insert(captor.capture());
        assertEquals("nobody", captor.getValue().getUsername());
        assertNull(captor.getValue().getUserId());
        assertFalse(captor.getValue().getSuccess());
    }

    @Test
    void loginWrongPassword_throwsAndWritesFailedLog() {
        when(userMapper.selectByUsername("900001")).thenReturn(user("000001"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(loginDto("900001", "wrong"), request()));
        assertEquals("账号或密码错误", ex.getMessage());
        verifyNoInteractions(tokenStore);
        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(loginLogMapper).insert(captor.capture());
        assertEquals("900001", captor.getValue().getUsername());
        assertNull(captor.getValue().getUserId());
        assertFalse(captor.getValue().getSuccess());
    }

    @Test
    void logoutWithBearer_revokesTokenAndWritesLogoutLog() {
        when(tokenStore.get("abc123")).thenReturn(
                new TokenStore.Entry(900001L, "900001", "管理员", "admin", System.currentTimeMillis() + 1000));

        authService.logout("Bearer abc123", request());

        verify(tokenStore).revoke("abc123");
        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(loginLogMapper).insert(captor.capture());
        LoginLog log = captor.getValue();
        assertEquals("logout", log.getType());
        assertEquals(900001L, log.getUserId());
        assertEquals("900001", log.getUsername());
        assertTrue(log.getSuccess());
        assertEquals("success", log.getMsg());
    }

    @Test
    void logoutWithUnknownToken_revokesWithoutLog() {
        when(tokenStore.get("abc123")).thenReturn(null);
        authService.logout("Bearer abc123", request());
        verify(tokenStore).revoke("abc123");
        verifyNoInteractions(loginLogMapper);
    }

    @Test
    void logoutWithoutBearer_doesNothing() {
        assertDoesNotThrow(() -> authService.logout(null, request()));
        assertDoesNotThrow(() -> authService.logout("abc123", request()));
        verifyNoInteractions(tokenStore, loginLogMapper);
    }

    @Test
    void meWithoutContext_throws() {
        BusinessException ex = assertThrows(BusinessException.class, authService::me);
        assertEquals("未登录", ex.getMessage());
    }

    @Test
    void meWithContext_returnsCurrentUserWithoutToken() {
        UserContext.set(new TokenStore.Entry(6L, "20210101", "学生甲", "student",
                System.currentTimeMillis() + 24 * 60 * 60 * 1000L));

        LoginUserVO vo = authService.me();

        assertEquals(6L, vo.getUserId());
        assertEquals("20210101", vo.getUsername());
        assertEquals("学生甲", vo.getRealName());
        assertEquals("student", vo.getRole());
        assertNull(vo.getToken());
    }
}
