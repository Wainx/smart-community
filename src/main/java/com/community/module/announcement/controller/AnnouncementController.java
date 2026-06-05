package com.community.module.announcement.controller;

import com.community.common.result.PageResult;
import com.community.common.result.Result;
import com.community.module.announcement.dto.AnnouncementQueryDTO;
import com.community.module.announcement.service.AnnouncementService;
import com.community.module.announcement.vo.AnnouncementVO;
import com.community.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 公告控制器（用户端）
 *
 * @author community
 */
@Slf4j
@RestController
@RequestMapping("/api/announcement")
@Tag(name = "公告管理", description = "公告查看相关接口")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    /**
     * 查询公告列表
     */
    @GetMapping("/list")
    @Operation(summary = "公告列表", description = "查询已发布的公告列表")
    public Result<PageResult<AnnouncementVO>> getList(AnnouncementQueryDTO dto,
                                                       @AuthenticationPrincipal LoginUser loginUser) {
        PageResult<AnnouncementVO> result = announcementService.getList(
                loginUser.getUserId(), loginUser.getTenantId(), dto);
        return Result.success(result);
    }

    /**
     * 查询公告详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "公告详情", description = "查询公告详情")
    public Result<AnnouncementVO> getDetail(@PathVariable Long id,
                                             @AuthenticationPrincipal LoginUser loginUser) {
        AnnouncementVO vo = announcementService.getDetail(id, loginUser.getUserId());
        return Result.success(vo);
    }

    /**
     * 标记已读
     */
    @PostMapping("/{id}/read")
    @Operation(summary = "标记已读", description = "标记公告为已读")
    public Result<Void> markAsRead(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        announcementService.markAsRead(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 查询未读数量
     */
    @GetMapping("/unread")
    @Operation(summary = "未读数量", description = "查询当前用户的未读公告数量")
    public Result<Long> getUnreadCount(@AuthenticationPrincipal LoginUser loginUser) {
        Long count = announcementService.getUnreadCount(loginUser.getUserId(), loginUser.getTenantId());
        return Result.success(count);
    }
}
