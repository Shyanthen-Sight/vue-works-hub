package com.tieedenn.backend.controller;

import com.tieedenn.backend.security.TokenStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import tools.jackson.databind.ObjectMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class ApiHttpTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TokenStore tokenStore;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void unauthenticated_returns401() throws Exception {
        mvc.perform(get("/api/notices"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("未登录"));
    }

    @Test
    void studentCallingAdminEndpoint_returns403() throws Exception {
        String token = tokenStore.issue(6L, "250223101101", "学生甲", "student");
        try {
            mvc.perform(post("/api/notices")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"测试\",\"content\":\"<p>正文</p>\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("没有操作权限"));
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void loginAndMe_returnResultEnvelopeWithoutPassword() throws Exception {
        String body = mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"900001\",\"password\":\"900001\"}"))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data.role").value("admin"))
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(body).path("data").path("token").asText();

        try {
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1))
                    .andExpect(jsonPath("$.data.username").value("900001"))
                    .andExpect(jsonPath("$.data.password").doesNotExist());
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void loginWrongPassword_returnsCode0() throws Exception {
        mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"900001\",\"password\":\"wrong\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("账号或密码错误"));
    }

    @Test
    void noticeList_returnsPageBeanEnvelope() throws Exception {
        String token = tokenStore.issue(6L, "250223101101", "学生甲", "student");
        try {
            mvc.perform(get("/api/notices").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1))
                    .andExpect(jsonPath("$.data.total").isNumber())
                    .andExpect(jsonPath("$.data.list").isArray());
        } finally {
            tokenStore.revoke(token);
        }
    }
}
