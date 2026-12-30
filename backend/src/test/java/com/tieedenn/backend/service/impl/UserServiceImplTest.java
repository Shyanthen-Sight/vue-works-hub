package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.UserQueryDTO;
import com.tieedenn.backend.dto.UserRoleDTO;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.vo.UserItemVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
class UserServiceImplTest {

    @Mock
    UserMapper userMapper;

    @Mock
    TokenStore tokenStore;

    @InjectMocks
    UserServiceImpl userService;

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

    private UserRoleDTO roleDto(String role) {
        UserRoleDTO dto = new UserRoleDTO();
        dto.setRole(role);
        return dto;
    }

    private User target(Long id, String role) {
        User u = new User();
        u.setId(id);
        u.setUsername("20210101");
        u.setRole(role);
        return u;
    }

    @Test
    void page_returnsUsersWithoutPassword() {
        UserItemVO vo = new UserItemVO();
        vo.setId(53L);
        vo.setUsername("250223101148");
        vo.setRole("student");
        when(userMapper.selectUserPage(any())).thenReturn(List.of(vo));

        PageBean<UserItemVO> result = userService.page(null);

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("250223101148", result.getList().get(0).getUsername());
    }

    @Test
    void pageIllegalRole_throws() {
        UserQueryDTO q = new UserQueryDTO();
        q.setRole("superadmin");
        BusinessException ex = assertThrows(BusinessException.class, () -> userService.page(q));
        assertEquals("角色只能是 student 或 admin", ex.getMessage());
        verifyNoInteractions(userMapper);
    }

    @Test
    void pageBlankKeywordAndRole_areTreatedAsNull() {
        UserQueryDTO q = new UserQueryDTO();
        q.setKeyword("   ");
        q.setRole("  ");
        when(userMapper.selectUserPage(q)).thenReturn(List.of());

        userService.page(q);

        assertNull(q.getKeyword());
        assertNull(q.getRole());
    }

    @Test
    void updateRoleIllegalRole_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.updateRole(53L, roleDto("teacher")));
        assertEquals("角色只能是 student 或 admin", ex.getMessage());
        assertThrows(BusinessException.class, () -> userService.updateRole(53L, null));
        verifyNoInteractions(userMapper, tokenStore);
    }

    @Test
    void updateRoleUnknownUser_throws() {
        when(userMapper.selectById(9999L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.updateRole(9999L, roleDto("admin")));
        assertEquals("用户不存在", ex.getMessage());
        verifyNoInteractions(tokenStore);
    }

    @Test
    void updateRoleSelf_throws() {
        when(userMapper.selectById(900001L)).thenReturn(target(900001L, "admin"));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.updateRole(900001L, roleDto("student")));
        assertEquals("不能修改自己的角色", ex.getMessage());
        verify(userMapper, never()).updateRole(any(), any());
        verifyNoInteractions(tokenStore);
    }

    @Test
    void updateRoleLastAdmin_throws() {
        when(userMapper.selectById(53L)).thenReturn(target(53L, "admin"));
        when(userMapper.countAdmin()).thenReturn(1);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.updateRole(53L, roleDto("student")));
        assertEquals("系统至少保留一名管理员", ex.getMessage());
        verify(userMapper, never()).updateRole(any(), any());
        verifyNoInteractions(tokenStore);
    }

    @Test
    void updateRoleSuccess_updatesDatabaseAndRevokesAllTokens() {
        when(userMapper.selectById(53L)).thenReturn(target(53L, "student"));

        userService.updateRole(53L, roleDto("admin"));

        verify(userMapper).updateRole(53L, "admin");
        verify(tokenStore).revokeByUserId(53L);
        verify(userMapper, never()).countAdmin();
    }

    @Test
    void updateRoleToSameAdminRole_isIdempotent() {
        when(userMapper.selectById(53L)).thenReturn(target(53L, "admin"));

        userService.updateRole(53L, roleDto("admin"));

        verify(userMapper).updateRole(53L, "admin");
        verify(tokenStore).revokeByUserId(53L);
    }
}
