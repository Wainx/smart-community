package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账单状态枚举
 *
 * @author community
 */
@Getter
@AllArgsConstructor
public enum BillStatus {

    /** 未缴纳 */
    UNPAID(0, "未缴纳"),

    /** 已缴纳 */
    PAID(1, "已缴纳"),

    /** 部分缴纳 */
    PARTIAL_PAID(2, "部分缴纳");

    /** 状态码 */
    private final Integer code;

    /** 状态描述 */
    private final String description;

    /**
     * 根据状态码获取枚举
     */
    public static BillStatus fromCode(Integer code) {
        for (BillStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的账单状态: " + code);
    }
}
