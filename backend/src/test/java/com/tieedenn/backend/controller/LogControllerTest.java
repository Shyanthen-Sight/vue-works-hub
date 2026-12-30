package com.tieedenn.backend.controller;

import com.tieedenn.backend.security.TokenStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class LogControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TokenStore tokenStore;

    private String adminToken() {
        return tokenStore.issue(900001L, "900001", "管理员", "admin");
    }

    @Test
    void unauthenticated_returns401() throws Exception {
        mvc.perform(get("/api/logs/login"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/logs/operation"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void student_returns403() throws Exception {
        String token = tokenStore.issue(6L, "20210101", "学生甲", "student");
        try {
            mvc.perform(get("/api/logs/login").header("Authorization", "Bearer " + token))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.msg").value("没有操作权限"));
            mvc.perform(get("/api/logs/operation").header("Authorization", "Bearer " + token))
                    .andExpect(status().isForbidden());
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void loginLogs_filterAndValidation() throws Exception {
        String token = adminToken();
        try {
            mvc.perform(get("/api/logs/login").param("type", "register")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("type 只能是 login 或 logout"));

            mvc.perform(get("/api/logs/login").param("type", "login").param("success", "false")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1))
                    .andExpect(jsonPath("$.data.total").isNumber())
                    .andExpect(jsonPath("$.data.list").isArray());
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void operationLogs_filterAndValidation() throws Exception {
        String token = adminToken();
        try {
            mvc.perform(get("/api/logs/operation").param("method", "GET")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("method 只能是 POST / PUT / DELETE"));

            mvc.perform(get("/api/logs/operation").param("module", "未知")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("module 取值非法"));

            mvc.perform(get("/api/logs/operation").param("module", "公告")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1))
                    .andExpect(jsonPath("$.data.total").isNumber())
                    .andExpect(jsonPath("$.data.list").isArray());
        } finally {
            tokenStore.revoke(token);
        }
    }
}
