package com.farm.gateway.filter;

import com.farm.gateway.config.GatewayJwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 网关全局 JWT 鉴权：
 * - 命中白名单：放行
 * - 否则校验 Authorization: Bearer xxx，通过则把用户身份放入 X-User-Id / X-User-Name 转发下游
 * - 校验失败：返回 401 JSON
 */
@Component
@Slf4j
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    /** 网关白名单（无需 JWT） */
    private static final List<String> ANON_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/captcha",
            "/api/file/**",
            "/actuator/**"
    );

    private final GatewayJwtUtil jwt;
    private final AntPathMatcher matcher = new AntPathMatcher();
    private static final ObjectMapper OM = new ObjectMapper();

    public JwtAuthGlobalFilter(GatewayJwtUtil jwt) { this.jwt = jwt; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 白名单放行
        for (String p : ANON_PATHS) {
            if (matcher.match(p, path)) {
                return chain.filter(exchange);
            }
        }

        // OPTIONS 预检放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethodValue())) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, "未登录或登录已过期");
        }
        String token = authHeader.substring(7);

        try {
            Claims claims = jwt.parse(token);
            Long uid = claims.get("uid", Long.class);
            String uname = claims.get("uname", String.class);
            if (uid == null) return reject(exchange, "Token 无 uid 字段");

            ServerHttpRequest mutated = request.mutate()
                    .header("X-User-Id", String.valueOf(uid))
                    .header("X-User-Name", uname == null ? "" : uname)
                    .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception e) {
            log.warn("JWT 校验失败 path={} reason={}", path, e.getMessage());
            return reject(exchange, "Token 无效或已过期");
        }
    }

    @Override
    public int getOrder() {
        return -100;   // 早于路由
    }

    private Mono<Void> reject(ServerWebExchange exchange, String msg) {
        ServerHttpResponse resp = exchange.getResponse();
        resp.setStatusCode(HttpStatus.UNAUTHORIZED);
        resp.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = new HashMap<>();
        body.put("code", 401);
        body.put("msg", msg);
        body.put("data", null);
        try {
            byte[] bytes = OM.writeValueAsBytes(body);
            DataBuffer buf = resp.bufferFactory().wrap(bytes);
            return resp.writeWith(Mono.just(buf));
        } catch (Exception e) {
            return resp.setComplete();
        }
    }
}
