package com.community.tenant;

import com.community.security.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 租户拦截器 - 从JWT中解析租户ID并存入ThreadLocal
 *
 * @author community
 */
@Slf4j
@Component
public class TenantInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    public TenantInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // OPTIONS 请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取 token
        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 解析 token 获取租户ID
        if (StringUtils.hasText(token)) {
            try {
                Long tenantId = jwtUtils.getTenantIdFromToken(token);
                if (tenantId != null) {
                    TenantContext.setTenantId(tenantId);
                    log.debug("设置租户上下文: tenantId={}", tenantId);
                }
            } catch (Exception e) {
                log.warn("解析token获取租户ID失败: {}", e.getMessage());
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 请求结束后清除租户上下文，防止内存泄漏
        TenantContext.clear();
        log.debug("清除租户上下文");
    }
}
