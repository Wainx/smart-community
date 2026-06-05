package com.community.websocket;

import com.community.security.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 认证拦截器
 * <p>
 * 在 WebSocket 握手时验证 JWT Token
 *
 * @author community
 */
@Slf4j
@Component
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    private final JwtUtils jwtUtils;

    public WebSocketAuthInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        // 从请求参数中获取 token
        if (request instanceof ServletServerHttpRequest servletRequest) {
            String token = servletRequest.getServletRequest().getParameter("token");

            if (token != null && jwtUtils.validateToken(token)) {
                // 将用户信息存入 WebSocket session
                Long userId = jwtUtils.getUserIdFromToken(token);
                Long tenantId = jwtUtils.getTenantIdFromToken(token);
                String username = jwtUtils.getUsernameFromToken(token);

                attributes.put("userId", userId);
                attributes.put("tenantId", tenantId);
                attributes.put("username", username);

                log.debug("WebSocket 认证成功: userId={}, username={}", userId, username);
                return true;
            }
        }

        log.warn("WebSocket 认证失败: token无效或缺失");
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 握手完成后的处理（暂无）
    }
}
