package com.community.module.repair.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报修工单 VO（返回给前端）
 *
 * @author community
 */
@Data
public class RepairVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单ID
     */
    private Long id;

    /**
     * 工单编号
     */
    private String orderNo;

    /**
     * 报修类别
     */
    private String category;

    /**
     * 报修标题
     */
    private String title;

    /**
     * 问题描述
     */
    private String description;

    /**
     * 图片URL列表
     */
    private List<String> images;

    /**
     * 报修地址
     */
    private String address;

    /**
     * 状态码
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 报修用户ID
     */
    private Long userId;

    /**
     * 报修用户姓名
     */
    private String userName;

    /**
     * 接单物业人员ID
     */
    private Long workerId;

    /**
     * 接单物业人员姓名
     */
    private String workerName;

    /**
     * 接单时间
     */
    private LocalDateTime acceptTime;

    /**
     * 维修完成时间
     */
    private LocalDateTime repairTime;

    /**
     * 验收完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 评分
     */
    private Integer rating;

    /**
     * 评价内容
     */
    private String comment;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
