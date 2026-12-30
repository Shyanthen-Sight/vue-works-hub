package com.tieedenn.backend.interceptor;

import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.method.HandlerMethod;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
class AuthInterceptorTest {

    static class DemoController {
        public void open() {
        }

        @RequireRole("admin")
        public void adminOnly() {
        }
    }

    private TokenStore tokenStore;
    private AuthInterceptor interceptor;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        tokenStore = new TokenStore();
        interceptor = new AuthInterceptor(tokenStore);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        body = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(body));
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/works");
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    private HandlerMethod handler(String method) throws Exception {
        return new HandlerMethod(new DemoController(), DemoController.class.getMethod(method));
    }

    @Test
    void optionsRequest_passesWithoutAuth() throws Exception {
        when(request.getMethod()).thenReturn("OPTIONS");
        assertTrue(interceptor.preHandle(request, response, handler("adminOnly")));
        verify(response, never()).setStatus(anyInt());
    }

    @Test
    void loginPath_passesWithoutAuth() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/login");
        assertTrue(interceptor.preHandle(request, response, handler("adminOnly")));
        verify(response, never()).setStatus(anyInt());
    }

    @Test
    void logsLoginPath_requiresAuth() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/logs/login");
        assertFalse(interceptor.preHandle(request, response, handler("adminOnly")));
        verify(response).setStatus(401);
    }

    @Test
    void nonHandlerMethod_passes() throws Exception {
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void missingHeader_rejectsWith401() throws Exception {
        assertFalse(interceptor.preHandle(request, response, handler("open")));
        verify(response).setStatus(401);
        assertTrue(body.toString().contains("未登录"));
        assertNull(UserContext.get());
    }

    @Test
    void invalidToken_rejectsWith401Expired() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer bad-token");
        assertFalse(interceptor.preHandle(request, response, handler("open")));
        verify(response).setStatus(401);
        assertTrue(body.toString().contains("登录已过期，请重新登录"));
        assertNull(UserContext.get());
    }

    @Test
    void validToken_setsContextAndAllows_thenAfterCompletionClears() throws Exception {
        String token = tokenStore.issue(900001L, "900001", "管理员", "admin");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        assertTrue(interceptor.preHandle(request, response, handler("open")));
        assertEquals(900001L, UserContext.userId());
        assertEquals("admin", UserContext.role());

        interceptor.afterCompletion(request, response, handler("open"), null);
        assertNull(UserContext.get());
    }

    @Test
    void studentAccessingAdminMethod_rejectsWith403AndClearsContext() throws Exception {
        String token = tokenStore.issue(6L, "20210101", "学生甲", "student");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        assertFalse(interceptor.preHandle(request, response, handler("adminOnly")));
        verify(response).setStatus(403);
        assertTrue(body.toString().contains("没有操作权限"));
        assertNull(UserContext.get());
    }

    @Test
    void adminAccessingAdminMethod_allows() throws Exception {
        String token = tokenStore.issue(900001L, "900001", "管理员", "admin");
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

        assertTrue(interceptor.preHandle(request, response, handler("adminOnly")));
        assertEquals("admin", UserContext.role());
    }
}
