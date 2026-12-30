package com.tieedenn.backend.filter;

import com.tieedenn.backend.common.IpUtil;
import com.tieedenn.backend.entity.OperationLog;
import com.tieedenn.backend.mapper.OperationLogMapper;
import com.tieedenn.backend.security.TokenStore;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class OperationLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(OperationLogFilter.class);
    private static final Pattern SKIP_LIKE = Pattern.compile("^/api/works/[^/]+/(view|like)$");
    private static final Set<String> SENSITIVE_KEYS = Set.of("password", "token", "accesstoken");
    private static final List<Rule> RULES = List.of(
            new Rule("任务", "POST", "^/api/tasks$", "布置任务"),
            new Rule("任务", "PUT", "^/api/tasks/\\d+$", "编辑任务"),
            new Rule("任务", "DELETE", "^/api/tasks/\\d+$", "删除任务"),
            new Rule("作品", "POST", "^/api/works$", "提交作品"),
            new Rule("作品", "PUT", "^/api/works/\\d+/status$", "状态流转"),
            new Rule("作品", "PUT", "^/api/works/\\d+$", "编辑作品"),
            new Rule("作品", "DELETE", "^/api/works/\\d+$", "删除作品"),
            new Rule("文件", "POST", "^/api/files/upload$", "上传文件"),
            new Rule("文件", "DELETE", "^/api/files/[^/]+$", "删除文件"),
            new Rule("评论", "POST", "^/api/comments$", "发表评论"),
            new Rule("评论", "DELETE", "^/api/comments/\\d+$", "删除评论"),
            new Rule("分类标签", "POST", "^/api/categories$", "新建分类"),
            new Rule("分类标签", "PUT", "^/api/categories/\\d+$", "编辑分类"),
            new Rule("分类标签", "DELETE", "^/api/categories/\\d+$", "删除分类"),
            new Rule("分类标签", "POST", "^/api/tags$", "新建标签"),
            new Rule("分类标签", "PUT", "^/api/tags/\\d+$", "重命名标签"),
            new Rule("分类标签", "DELETE", "^/api/tags/\\d+$", "删除标签"),
            new Rule("评分", "POST", "^/api/scores$", "提交评分"),
            new Rule("评分", "PUT", "^/api/scores/\\d+$", "修改评分"),
            new Rule("公告", "POST", "^/api/notices/attachments$", "上传公告附件"),
            new Rule("公告", "POST", "^/api/notices/\\d+/confirm$", "已读确认"),
            new Rule("公告", "PUT", "^/api/notices/\\d+/pin$", "PIN"),
            new Rule("公告", "PUT", "^/api/notices/\\d+$", "编辑公告"),
            new Rule("公告", "DELETE", "^/api/notices/\\d+$", "删除公告"),
            new Rule("公告", "POST", "^/api/notices$", "发布公告"),
            new Rule("角色", "PUT", "^/api/users/\\d+/role$", "修改用户角色")
    );

    private final ObjectMapper objectMapper;
    private final TokenStore tokenStore;
    private final OperationLogMapper operationLogMapper;

    public OperationLogFilter(ObjectMapper objectMapper, TokenStore tokenStore,
                              OperationLogMapper operationLogMapper) {
        this.objectMapper = objectMapper;
        this.tokenStore = tokenStore;
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        boolean write = "POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method);
        if (!write || "/api/login".equals(uri) || "/api/logout".equals(uri)
                || SKIP_LIKE.matcher(uri).matches()) {
            chain.doFilter(request, response);
            return;
        }
        long start = System.currentTimeMillis();
        String contentType = request.getContentType();
        boolean json = contentType != null && contentType.toLowerCase().contains("application/json");
        HttpServletRequest req = json ? new ContentCachingRequestWrapper(request, 10 * 1024 * 1024) : request;
        ContentCachingResponseWrapper res = new ContentCachingResponseWrapper(response);
        try {
            chain.doFilter(req, res);
        } finally {
            try {
                save(req, res, method, uri, json, contentType, start);
            } catch (Exception e) {
                log.warn("写入操作日志失败", e);
            }
            res.copyBodyToResponse();
        }
    }

    private void save(HttpServletRequest req, ContentCachingResponseWrapper res, String method,
                      String uri, boolean json, String contentType, long start) throws Exception {
        int status = res.getStatus();
        if (status == 401) {
            return;
        }
        int code = 0;
        String msg = null;
        byte[] body = res.getContentAsByteArray();
        if (body.length > 0) {
            try {
                JsonNode node = objectMapper.readTree(body);
                if (node != null && node.has("code")) {
                    code = node.path("code").asInt(0);
                    msg = node.path("msg").asText(null);
                }
            } catch (Exception ignored) {
            }
        }
        if (msg == null || msg.isBlank()) {
            if (status == 403) {
                msg = "没有操作权限";
            } else if (status == 413) {
                msg = "上传文件超过大小限制";
            } else if (status >= 500) {
                msg = "服务器内部错误，请稍后重试";
            } else {
                msg = "success";
            }
        }
        String header = req.getHeader("Authorization");
        String token = header != null && header.startsWith("Bearer ") ? header.substring(7).trim() : null;
        TokenStore.Entry entry = token == null ? null : tokenStore.get(token);
        if (entry == null) {
            return;
        }
        Map<String, Object> params = collectParams(req, json, contentType);
        mask(params);
        String paramsJson = params.isEmpty() ? null : objectMapper.writeValueAsString(params);
        if (paramsJson != null && paramsJson.length() > 4000) {
            paramsJson = paramsJson.substring(0, 4000);
        }
        String module = "其他";
        String action = method + " " + uri;
        for (Rule rule : RULES) {
            if (rule.method().equals(method) && uri.matches(rule.uriRegex())) {
                module = rule.module();
                action = rule.action();
                if ("PIN".equals(action)) {
                    Object pinned = params.get("isPinned");
                    boolean value = Boolean.TRUE.equals(pinned)
                            || "true".equalsIgnoreCase(String.valueOf(pinned));
                    action = value ? "设置置顶" : "取消置顶";
                }
                break;
            }
        }
        OperationLog record = new OperationLog();
        record.setUserId(entry.userId());
        record.setUsername(entry.username());
        record.setRealName(entry.realName());
        record.setRole(entry.role());
        record.setModule(module);
        record.setAction(action);
        record.setMethod(method);
        record.setUri(uri);
        record.setParams(paramsJson);
        record.setSuccess(status == 200 && code == 1);
        record.setCode(code);
        record.setMsg(msg.length() > 255 ? msg.substring(0, 255) : msg);
        record.setHttpStatus(status);
        record.setDurationMs(System.currentTimeMillis() - start);
        record.setIp(IpUtil.getClientIp(req));
        operationLogMapper.insert(record);
    }

    private Map<String, Object> collectParams(HttpServletRequest req, boolean json, String contentType) {
        Map<String, Object> params = new LinkedHashMap<>();
        Map<String, String[]> query = req.getParameterMap();
        if (query != null) {
            for (Map.Entry<String, String[]> e : query.entrySet()) {
                String[] values = e.getValue();
                if (values == null || values.length == 0) {
                    continue;
                }
                params.put(e.getKey(), values.length == 1 ? values[0] : List.of(values));
            }
        }
        if (json) {
            try {
                if (req instanceof ContentCachingRequestWrapper wrapper) {
                    JsonNode node = objectMapper.readTree(wrapper.getContentAsByteArray());
                    if (node != null && node.isObject()) {
                        var fields = node.properties();
                        for (var field : fields) {
                            params.put(field.getKey(), objectMapper.convertValue(field.getValue(), Object.class));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        } else if (contentType != null && contentType.toLowerCase().contains("multipart/form-data")) {
            Map<String, Object> meta = new HashMap<>();
            meta.put("contentType", "multipart/form-data");
            meta.put("size", req.getContentLengthLong());
            String type = req.getParameter("type");
            if (type != null) {
                meta.put("type", type);
            }
            try {
                var parts = req.getParts();
                if (parts != null) {
                    for (var part : parts) {
                        if (part.getSubmittedFileName() != null) {
                            meta.put("fileName", part.getSubmittedFileName());
                            meta.put("fileSize", part.getSize());
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            params.putAll(meta);
        }
        return params;
    }

    @SuppressWarnings("unchecked")
    private void mask(Object value) {
        if (value instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                if (e.getKey() != null && SENSITIVE_KEYS.contains(e.getKey().toString().toLowerCase())) {
                    ((Map<Object, Object>) map).put(e.getKey(), "******");
                } else {
                    mask(e.getValue());
                }
            }
        } else if (value instanceof List<?> list) {
            for (Object item : list) {
                mask(item);
            }
        }
    }

    private record Rule(String module, String method, String uriRegex, String action) {
    }
}
