package com.community.module.announcement.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 公告查询 DTO
 *
 * @author community
 */
@Data
public class AnnouncementQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 公告类型
     */
    private Integer type;

    /**
     * 公告状态
     */
    private Integer status;

    /**
     * 关键词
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
