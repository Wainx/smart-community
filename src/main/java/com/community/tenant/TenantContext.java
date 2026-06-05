package com.community.tenant;

/**
 * 租户上下文 - 使用ThreadLocal存储当前请求的租户ID
 *
 * @author community
 */
public class TenantContext {

    private static final ThreadLocal<Long> TENANT_ID = new ThreadLocal<>();

    /**
     * 设置租户ID
     *
     * @param tenantId 租户ID
     */
    public static void setTenantId(Long tenantId) {
        TENANT_ID.set(tenantId);
    }

    /**
     * 获取租户ID
     *
     * @return 租户ID
     */
    public static Long getTenantId() {
        return TENANT_ID.get();
    }

    /**
     * 清除租户ID（防止内存泄漏）
     */
    public static void clear() {
        TENANT_ID.remove();
    }

    /**
     * 判断是否有租户上下文
     *
     @return 是否有租户ID
     */
    public static boolean hasTenantId() {
        return TENANT_ID.get() != null;
    }
}
