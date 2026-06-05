package com.community.module.bill.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 缴费账单实体类
 *
 * @author community
 */
@Data
@TableName("t_bill")
public class Bill implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 账单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 账单编号
     */
    private String billNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 账单类型：物业费/水费/电费/燃气费
     */
    private String billType;

    /**
     * 应缴金额
     */
    private BigDecimal amount;

    /**
     * 已缴金额
     */
    private BigDecimal paidAmount;

    /**
     * 状态：0-未缴 1-已缴 2-部分缴纳
     */
    private Integer status;

    /**
     * 账单月份：2026-06
     */
    private String billMonth;

    /**
     * 缴费时间
     */
    private LocalDateTime payTime;

    /**
     * 缴费方式
     */
    private String payMethod;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
