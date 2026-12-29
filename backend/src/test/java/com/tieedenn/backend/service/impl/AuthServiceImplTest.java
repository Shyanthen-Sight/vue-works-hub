package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.vo.LoginUserVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    UserMapper userMapper;

    @Mock
    TokenStore tokenStore;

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

    @Test
    void loginSuccess_returnsTokenAndUserInfo() {
        when(userMapper.selectByUsername("900001")).thenReturn(user("000001"));
        when(tokenStore.issue(900001L, "900001", "管理员", "admin")).thenReturn("test-token");

        LoginUserVO vo = authService.login(loginDto("900001", "000001"));

        assertEquals("test-token", vo.getToken());
        assertEquals(900001L, vo.getUserId());
        assertEquals("900001", vo.getUsername());
        assertEquals("管理员", vo.getRealName());
        assertEquals("admin", vo.getRole());
        verify(tokenStore).issue(900001L, "900001", "管理员", "admin");
    }

    @Test
    void loginBlankInput_throwsAndDoesNotQueryDatabase() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(loginDto("  ", "000001")));
        assertEquals("账号或密码错误", ex.getMessage());
        verifyNoInteractions(userMapper, tokenStore);
    }

    @Test
    void loginUnknownUser_throwsAndDoesNotIssueToken() {
        when(userMapper.selectByUsername("nobody")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(loginDto("nobody", "123456")));
        assertEquals("账号或密码错误", ex.getMessage());
        verifyNoInteractions(tokenStore);
    }

    @Test
    void loginWrongPassword_throwsAndDoesNotIssueToken() {
        when(userMapper.selectByUsername("900001")).thenReturn(user("000001"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> authService.login(loginDto("900001", "wrong")));
        assertEquals("账号或密码错误", ex.getMessage());
        verifyNoInteractions(tokenStore);
    }

    @Test
    void logoutWithBearer_revokesToken() {
        authService.logout("Bearer abc123");
        verify(tokenStore).revoke("abc123");
    }

    @Test
    void logoutWithoutBearer_doesNothing() {
        assertDoesNotThrow(() -> authService.logout(null));
        assertDoesNotThrow(() -> authService.logout("abc123"));
        verifyNoInteractions(tokenStore);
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
