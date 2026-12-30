package com.tieedenn.backend.controller;

import com.tieedenn.backend.security.TokenStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NoticeControllerTest {

    @Autowired MockMvc mvc;
    @Autowired TokenStore tokenStore;
    @Autowired ObjectMapper objectMapper;

    @Value("${file.upload-path}")
    String uploadPath;

    String adminToken;
    String studentToken;

    @BeforeEach
    void issueTokens() {
        adminToken = tokenStore.issue(900001L, "900001", "张明", "admin");
        studentToken = tokenStore.issue(6L, "250223101101", "学生甲", "student");
    }

    @AfterEach
    void revokeTokens() {
        tokenStore.revoke(adminToken);
        tokenStore.revoke(studentToken);
    }

    @Test
    void unauthenticated_returns401() throws Exception {
        mvc.perform(get("/api/notices"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("未登录"));
    }

    @Test
    void studentCallingAdminEndpoints_returns403() throws Exception {
        String body = "{\"title\":\"测试\",\"content\":\"<p>正文</p>\"}";
        mvc.perform(post("/api/notices")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("没有操作权限"));

        mvc.perform(get("/api/notices/1/readers")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBlankTitle_returnsCode0() throws Exception {
        mvc.perform(post("/api/notices")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \",\"content\":\"<p>正文</p>\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("标题不能为空"));
    }

    @Test
    void fullCrudFlow_returnsExpectedEnvelopes() throws Exception {
        String createBody = mvc.perform(post("/api/notices")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"期末安排\",\"content\":\"<p>请大家按时提交</p><script>alert(1)</script>\",\"isPinned\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data").isNumber())
                .andReturn().getResponse().getContentAsString();
        long noticeId = objectMapper.readTree(createBody).path("data").asLong();

        mvc.perform(get("/api/notices/{id}", noticeId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data.title").value("期末安排"))
                .andExpect(jsonPath("$.data.content").value("<p>请大家按时提交</p>"))
                .andExpect(jsonPath("$.data.isPinned").value(true))
                .andExpect(jsonPath("$.data.attachments").isArray());

        mvc.perform(get("/api/notices")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("keyword", "期末"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.list").isArray());

        mvc.perform(get("/api/notices/unread-count")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data").isNumber());

        mvc.perform(put("/api/notices/{id}", noticeId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"期末安排（已更新）\",\"attachments\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1));

        mvc.perform(put("/api/notices/{id}/pin", noticeId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isPinned\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1));

        // 确认幂等：两次都成功
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/api/notices/{id}/confirm", noticeId)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(1));
        }

        mvc.perform(get("/api/notices/{id}/readers", noticeId)
                        .header("Authorization", "Bearer " + adminToken)
                        .param("confirmed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.list").isArray());

        mvc.perform(delete("/api/notices/{id}", noticeId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1));

        mvc.perform(get("/api/notices/{id}", noticeId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("公告不存在"));

        // 逻辑删除后仍保留确认追溯
        mvc.perform(get("/api/notices/{id}/readers", noticeId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1));
    }

    @Test
    void uploadAttachment_returnsFileId() throws Exception {
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile file = new MockMultipartFile("file", "截图.png", "image/png", png);

        String body = mvc.perform(multipart("/api/notices/attachments")
                        .file(file)
                        .param("type", "image")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(1))
                .andExpect(jsonPath("$.data.fileId").isString())
                .andExpect(jsonPath("$.data.fileName").value("截图.png"))
                .andExpect(jsonPath("$.data.type").value("image"))
                .andReturn().getResponse().getContentAsString();

        String fileId = objectMapper.readTree(body).path("data").path("fileId").asText();
        Path saved = Paths.get(uploadPath).toAbsolutePath().normalize().resolve("notice/" + fileId + ".png");
        assertTrue(Files.isRegularFile(saved));
        Files.deleteIfExists(saved);
    }

    @Test
    void uploadAttachmentInvalidType_returnsCode0() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.zip", "application/zip", new byte[]{1});
        mvc.perform(multipart("/api/notices/attachments")
                        .file(file)
                        .param("type", "zip")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("附件类型只能是 image 或 attachment"));
    }
}
