package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 公告状态枚举
 *
 * @author community
 */
@Getter
@AllArgsConstructor
public enum AnnouncementStatus {

    /** 草稿 */
    DRAFT(0, "草稿"),

    /** 已发布 */
    PUBLISHED(1, "已发布"),

    /** 已撤回 */
    WITHDRAWN(2, "已撤回");

    /** 状态码 */
    private final Integer code;

    /** 状态描述 */
    private final String description;

    /**
     * 根据状态码获取枚举
     */
    public static AnnouncementStatus fromCode(Integer code) {
        for (AnnouncementStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的公告状态: " + code);
    }
}
