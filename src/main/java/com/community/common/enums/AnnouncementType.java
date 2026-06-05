package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 公告类型枚举
 *
 * @author community
 */
@Getter
@AllArgsConstructor
public enum AnnouncementType {

    /** 通知 */
    NOTICE(1, "通知"),

    /** 活动 */
    ACTIVITY(2, "活动"),

    /** 紧急 */
    URGENT(3, "紧急");

    /** 类型码 */
    private final Integer code;

    /** 类型描述 */
    private final String description;

    /**
     * 根据类型码获取枚举
     */
    public static AnnouncementType fromCode(Integer code) {
        for (AnnouncementType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的公告类型: " + code);
    }
}
