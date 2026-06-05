package com.community.module.repair.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 报修查询 DTO
 *
 * @author community
 */
@Data
public class RepairQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单状态
     */
    private Integer status;

    /**
     * 报修类别
     */
    private String category;

    /**
     * 关键词（标题、描述）
     */
    private String keyword;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
