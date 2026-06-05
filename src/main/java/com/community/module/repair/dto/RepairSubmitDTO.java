package com.community.module.repair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 报修提交 DTO
 *
 * @author community
 */
@Data
public class RepairSubmitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报修类别：水电/门窗/家电/其他
     */
    @NotBlank(message = "报修类别不能为空")
    private String category;

    /**
     * 报修标题
     */
    @NotBlank(message = "报修标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;

    /**
     * 问题描述
     */
    @Size(max = 1000, message = "描述长度不能超过1000个字符")
    private String description;

    /**
     * 图片URL列表
     */
    private List<String> images;

    /**
     * 报修地址
     */
    @NotBlank(message = "报修地址不能为空")
    private String address;
}
