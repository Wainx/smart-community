package com.community.module.bill.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账单 VO
 *
 * @author community
 */
@Data
public class BillVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 账单ID
     */
    private Long id;

    /**
     * 账单编号
     */
    private String billNo;

    /**
     * 账单类型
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
     * 待缴金额
     */
    private BigDecimal unpaidAmount;

    /**
     * 状态码
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 账单月份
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
    private LocalDateTime createTime;
}
