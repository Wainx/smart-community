package com.community.module.bill.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 缴费 DTO
 *
 * @author community
 */
@Data
public class BillPayDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 缴费金额
     */
    @NotNull(message = "缴费金额不能为空")
    @DecimalMin(value = "0.01", message = "缴费金额必须大于0")
    private BigDecimal amount;

    /**
     * 缴费方式
     */
    @NotBlank(message = "缴费方式不能为空")
    private String payMethod;
}
