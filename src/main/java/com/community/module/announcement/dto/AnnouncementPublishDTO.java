package com.community.module.announcement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公告发布 DTO
 *
 * @author community
 */
@Data
public class AnnouncementPublishDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 公告标题
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    /**
     * 公告内容
     */
    @NotBlank(message = "公告内容不能为空")
    private String content;

    /**
     * 类型：1-通知 2-活动 3-紧急
     */
    @NotNull(message = "公告类型不能为空")
    private Integer type;

    /**
     * 优先级：0-普通 1-重要 2-紧急
     */
    private Integer priority = 0;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
}
