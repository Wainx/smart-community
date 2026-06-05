package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报修工单状态枚举
 *
 * @author community
 */
@Getter
@AllArgsConstructor
public enum RepairStatus {

    /** 待接单 */
    PENDING(0, "待接单"),

    /** 已接单 */
    ACCEPTED(1, "已接单"),

    /** 维修中 */
    REPAIRING(2, "维修中"),

    /** 待验收 */
    PENDING_REVIEW(3, "待验收"),

    /** 已完成 */
    COMPLETED(4, "已完成"),

    /** 已评价 */
    EVALUATED(5, "已评价");

    /** 状态码 */
    private final Integer code;

    /** 状态描述 */
    private final String description;

    /**
     * 根据状态码获取枚举
     */
    public static RepairStatus fromCode(Integer code) {
        for (RepairStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的工单状态: " + code);
    }
}
