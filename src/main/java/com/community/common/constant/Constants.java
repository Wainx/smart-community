package com.community.common.constant;

/**
 * 系统常量
 *
 * @author community
 */
public class Constants {

    private Constants() {
        // 私有构造函数，防止实例化
    }

    // ========== 用户相关 ==========

    /** 默认密码 */
    public static final String DEFAULT_PASSWORD = "123456";

    /** 用户状态：启用 */
    public static final Integer USER_STATUS_ENABLE = 1;

    /** 用户状态：禁用 */
    public static final Integer USER_STATUS_DISABLE = 0;

    // ========== 角色相关 ==========

    /** 角色标识：超级管理员 */
    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";

    /** 角色标识：社区管理员 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 角色标识：社区居民 */
    public static final String ROLE_RESIDENT = "RESIDENT";

    /** 角色标识：物业人员 */
    public static final String ROLE_WORKER = "WORKER";

    // ========== 租户相关 ==========

    /** 全局租户ID（系统级角色使用） */
    public static final Long GLOBAL_TENANT_ID = 0L;

    // ========== Redis Key 前缀 ==========

    /** 用户信息缓存前缀 */
    public static final String REDIS_USER_PREFIX = "smart:user:";

    /** 验证码缓存前缀 */
    public static final String REDIS_CAPTCHA_PREFIX = "smart:captcha:";

    /** 报修工单锁前缀 */
    public static final String REDIS_REPAIR_LOCK_PREFIX = "smart:repair:lock:";

    /** 公告缓存前缀 */
    public static final String REDIS_ANNOUNCEMENT_PREFIX = "smart:announcement:";

    /** 在线用户前缀 */
    public static final String REDIS_ONLINE_PREFIX = "smart:online:";

    // ========== 分页相关 ==========

    /** 默认页码 */
    public static final int DEFAULT_PAGE_NUM = 1;

    /** 默认每页大小 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** 最大每页大小 */
    public static final int MAX_PAGE_SIZE = 100;

    // ========== 文件上传相关 ==========

    /** 允许的图片类型 */
    public static final String[] ALLOW_IMAGE_TYPES = {
            "image/jpeg", "image/png", "image/gif", "image/webp"
    };

    /** 最大文件大小（10MB） */
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
}
