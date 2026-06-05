package com.community.module.bill.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 账单查询 DTO
 *
 * @author community
 */
@Data
public class BillQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 账单类型
     */
    private String billType;

    /**
     * 账单状态
     */
    private Integer status;

    /**
     * 账单月份
     */
    private String billMonth;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
