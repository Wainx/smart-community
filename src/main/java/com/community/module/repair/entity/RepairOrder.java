package com.community.module.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报修工单实体类
 *
 * @author community
 */
@Data
@TableName("t_repair_order")
public class RepairOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 工单编号
     */
    private String orderNo;

    /**
     * 报修用户ID
     */
    private Long userId;

    /**
     * 报修类别：水电/门窗/家电/其他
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
     * 图片URL(JSON数组)
     */
    private String images;

    /**
     * 报修地址
     */
    private String address;

    /**
     * 状态：0-待接单 1-已接单 2-维修中 3-待验收 4-已完成 5-已评价
     */
    private Integer status;

    /**
     * 接单物业人员ID
     */
    private Long workerId;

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
     * 评分：1-5星
     */
    private Integer rating;

    /**
     * 评价内容
     */
    private String comment;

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

    /**
     * 乐观锁版本号
     */
    @Version
    private Integer version;
}
