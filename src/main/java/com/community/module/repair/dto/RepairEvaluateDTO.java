package com.community.module.repair.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 报修评价 DTO
 *
 * @author community
 */
@Data
public class RepairEvaluateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评分：1-5星
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最小1星")
    @Max(value = 5, message = "评分最大5星")
    private Integer rating;

    /**
     * 评价内容
     */
    private String comment;
}
