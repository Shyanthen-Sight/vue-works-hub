package com.tieedenn.backend.common;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HtmlSanitizerTest {
    @Test
    void removesScriptAndOnEvent() {
        String clean = HtmlSanitizer.sanitize("<p onclick=\"x()\">正文</p><script>alert(1)</script>");
        assertEquals("<p>正文</p>", clean);
    }
    @Test void keepsRichTextAndDownloadUrl() {
        String html = "<h2>标题</h2><p><img src=\"/api/files/download?fileId=f_123\"></p>";
        assertTrue(HtmlSanitizer.sanitize(html).contains("/api/files/download?fileId=f_123"));
    }
    @Test void blankAfterClean() {
        assertFalse(HtmlSanitizer.hasText(HtmlSanitizer.sanitize("<script>alert(1)</script>")));
    }
}
