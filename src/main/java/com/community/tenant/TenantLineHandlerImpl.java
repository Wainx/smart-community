package com.community.tenant;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.community.common.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 多租户处理器实现
 * <p>
 * 核心实现：自动为SQL注入 tenant_id 条件
 *
 * @author community
 */
@Slf4j
@Component
public class TenantLineHandlerImpl implements TenantLineHandler {

    /**
     * 需要排除的表（不需要租户隔离的表）
     */
    private static final List<String> EXCLUDE_TABLES = Arrays.asList(
            "t_tenant",           // 租户表本身
            "t_permission",       // 权限表（全局共享）
            "t_role_permission"   // 角色权限关联表（全局共享）
    );

    /**
     * 获取租户ID
     * <p>
     * 从ThreadLocal中获取当前请求的租户ID
     *
     * @return 租户ID的SQL表达式
     */
    @Override
    public Expression getTenantId() {
        Long tenantId = TenantContext.getTenantId();

        // 如果没有租户上下文，使用全局租户ID（用于系统级操作）
        if (tenantId == null) {
            log.warn("租户上下文为空，使用全局租户ID");
            tenantId = Constants.GLOBAL_TENANT_ID;
        }

        log.debug("SQL注入租户ID: {}", tenantId);
        return new LongValue(tenantId);
    }

    /**
     * 获取租户字段名
     *
     * @return 租户字段名
     */
    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    /**
     * 判断是否忽略指定表的租户过滤
     *
     * @param tableName 表名
     * @return true-忽略（不注入租户条件）, false-不忽略（注入租户条件）
     */
    @Override
    public boolean ignoreTable(String tableName) {
        boolean ignore = EXCLUDE_TABLES.contains(tableName);
        if (ignore) {
            log.debug("表 {} 跳过租户过滤", tableName);
        }
        return ignore;
    }
}
