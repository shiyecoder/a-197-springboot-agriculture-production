package com.farm.config;

import com.farm.common.R;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 网关已统一鉴权后，下游服务通过请求头读取用户上下文：
 * - X-User-Id   登录用户主键
 * - X-User-Name 登录用户名
 *
 * 同时强制要求请求必须经过网关（白名单端点除外），防止下游被直连绕过。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class HeaderUserFilter implements Filter {

    private static final ObjectMapper OM = new ObjectMapper();

    /** 下游允许“无 X-User-Id”访问的路径前缀（与网关白名单保持一致） */
    private static final String[] ANON_PREFIX = {
            "/auth/login", "/auth/register", "/auth/captcha",
            "/file/", "/error", "/actuator"
    };

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, resp);
            return;
        }

        String uri = request.getRequestURI();
        String uidHeader = request.getHeader("X-User-Id");
        String unameHeader = request.getHeader("X-User-Name");

        if (uidHeader != null && !uidHeader.isEmpty()) {
            try {
                UserContext.set(Long.parseLong(uidHeader),
                        unameHeader == null ? "" : unameHeader);
            } catch (NumberFormatException ignored) { }
        }

        try {
            if (uidHeader != null || isAnon(uri)) {
                chain.doFilter(req, resp);
                return;
            }
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(OM.writeValueAsString(R.fail(401, "未登录或未经过网关")));
        } finally {
            UserContext.clear();
        }
    }

    private static boolean isAnon(String uri) {
        for (String p : ANON_PREFIX) {
            if (uri.startsWith(p)) return true;
        }
        return false;
    }
}
