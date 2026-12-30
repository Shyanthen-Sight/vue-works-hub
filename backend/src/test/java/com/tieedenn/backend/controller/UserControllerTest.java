package com.tieedenn.backend.controller;

import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TokenStore tokenStore;

    @Autowired
    UserMapper userMapper;

    private String adminToken() {
        return tokenStore.issue(1L, "900001", "管理员", "admin");
    }

    private String studentToken() {
        return tokenStore.issue(6L, "250223101101", "学生甲", "student");
    }

    @Test
    void unauthenticated_returns401() throws Exception {
        mvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.msg").value("未登录"));
    }

    @Test
    void student_returns403() throws Exception {
        String token = studentToken();
        try {
            mvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.msg").value("没有操作权限"));
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void list_returnsUsersWithoutPassword() throws Exception {
        String token = adminToken();
        try {
            mvc.perform(get("/api/users").param("pageNum", "1").param("pageSize", "10")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1))
                    .andExpect(jsonPath("$.data.total").isNumber())
                    .andExpect(jsonPath("$.data.list").isArray())
                    .andExpect(jsonPath("$.data.list[0].password").doesNotExist());
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void listIllegalRole_returnsCode0() throws Exception {
        String token = adminToken();
        try {
            mvc.perform(get("/api/users").param("role", "superadmin")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("角色只能是 student 或 admin"));
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void updateRoleGuardrails() throws Exception {
        String token = adminToken();
        try {
            mvc.perform(put("/api/users/1/role")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"role\":\"student\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("不能修改自己的角色"));

            mvc.perform(put("/api/users/999999/role")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"role\":\"admin\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("用户不存在"));

            mvc.perform(put("/api/users/6/role")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"role\":\"teacher\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("角色只能是 student 或 admin"));
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void updateRoleSuccess_revokesTargetTokens() throws Exception {
        User target = userMapper.selectByUsername("250223101101");
        assertNotNull(target);
        String originalRole = target.getRole();
        String token = adminToken();
        String targetToken = tokenStore.issue(target.getId(), target.getUsername(),
                target.getRealName(), originalRole);
        try {
            mvc.perform(put("/api/users/" + target.getId() + "/role")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"role\":\"admin\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1));

            assertEquals("admin", userMapper.selectById(target.getId()).getRole());
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + targetToken))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.msg").value("登录已过期，请重新登录"));
        } finally {
            userMapper.updateRole(target.getId(), originalRole);
            tokenStore.revoke(token);
            tokenStore.revoke(targetToken);
        }
    }
}
