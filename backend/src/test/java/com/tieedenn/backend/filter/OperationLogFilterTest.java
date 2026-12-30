package com.tieedenn.backend.filter;

import com.tieedenn.backend.security.TokenStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class OperationLogFilterTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TokenStore tokenStore;

    @Autowired
    JdbcTemplate jdbc;

    private String adminToken() {
        return tokenStore.issue(900001L, "900001", "管理员", "admin");
    }

    private String studentToken() {
        return tokenStore.issue(6L, "20210101", "学生甲", "student");
    }

    private int countLogs() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM operation_log", Integer.class);
        return count == null ? 0 : count;
    }

    @Test
    void writeRequest_logsOperationWithMaskedParamsAndKeepsResponseBody() throws Exception {
        String token = adminToken();
        int before = countLogs();
        try {
            String body = mvc.perform(post("/api/notices")
                            .header("Authorization", "Bearer " + token)
                            .header("X-Forwarded-For", "10.20.30.40, 127.0.0.1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"日志脱敏测试\",\"content\":\"<p>正文</p>\","
                                    + "\"password\":\"secret123\",\"token\":\"raw-token\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1))
                    .andExpect(jsonPath("$.data").isNumber())
                    .andReturn().getResponse().getContentAsString();
            assertFalse(body.isBlank());

            assertEquals(before + 1, countLogs());
            var row = jdbc.queryForMap("SELECT module, action, method, uri, params, success, code, msg, "
                    + "http_status, ip FROM operation_log ORDER BY id DESC LIMIT 1");
            assertEquals("公告", row.get("module"));
            assertEquals("发布公告", row.get("action"));
            assertEquals("POST", row.get("method"));
            assertEquals("/api/notices", row.get("uri"));
            assertEquals(Boolean.TRUE, row.get("success"));
            assertEquals(1, (Integer) row.get("code"));
            assertEquals(200, (Integer) row.get("http_status"));
            assertEquals("10.20.30.40", row.get("ip"));
            String params = (String) row.get("params");
            assertNotNull(params);
            assertTrue(params.contains("******"));
            assertFalse(params.contains("secret123"));
            assertFalse(params.contains("raw-token"));
        } finally {
            jdbc.update("DELETE FROM notice WHERE title = ?", "日志脱敏测试");
            tokenStore.revoke(token);
        }
    }

    @Test
    void unauthorizedWrite_isNotLogged() throws Exception {
        int before = countLogs();
        mvc.perform(post("/api/notices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"不该记录\",\"content\":\"<p>正文</p>\"}"))
                .andExpect(status().isUnauthorized());
        assertEquals(before, countLogs());
    }

    @Test
    void forbiddenWrite_isLoggedWithFailureResult() throws Exception {
        String token = studentToken();
        int before = countLogs();
        try {
            mvc.perform(post("/api/notices")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"越权测试\",\"content\":\"<p>正文</p>\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.msg").value("没有操作权限"));

            assertEquals(before + 1, countLogs());
            var row = jdbc.queryForMap("SELECT success, code, msg, http_status, action FROM operation_log ORDER BY id DESC LIMIT 1");
            assertEquals(Boolean.FALSE, row.get("success"));
            assertEquals(0, (Integer) row.get("code"));
            assertEquals("没有操作权限", row.get("msg"));
            assertEquals(403, (Integer) row.get("http_status"));
            assertEquals("发布公告", row.get("action"));
        } finally {
            tokenStore.revoke(token);
        }
    }

    @Test
    void getAndSkippedWriteOperations_areNotLogged() throws Exception {
        String token = adminToken();
        int before = countLogs();
        try {
            mvc.perform(get("/api/notices").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
            mvc.perform(post("/api/works/1/view").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
            mvc.perform(post("/api/works/1/like").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
            assertEquals(before, countLogs());
        } finally {
            tokenStore.revoke(token);
        }
    }
}
