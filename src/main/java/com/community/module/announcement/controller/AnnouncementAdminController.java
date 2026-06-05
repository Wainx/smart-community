package com.community.module.announcement.controller;

import com.community.common.result.Result;
import com.community.module.announcement.dto.AnnouncementPublishDTO;
import com.community.module.announcement.service.AnnouncementService;
import com.community.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 公告管理控制器（管理员端）
 *
 * @author community
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/announcement")
@Tag(name = "公告管理-管理员", description = "管理员公告管理接口")
@PreAuthorize("hasRole('ADMIN')")
public class AnnouncementAdminController {

    private final AnnouncementService announcementService;

    public AnnouncementAdminController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    /**
     * 发布公告
     */
    @PostMapping("/publish")
    @Operation(summary = "发布公告", description = "管理员发布新公告")
    public Result<Long> publish(@Valid @RequestBody AnnouncementPublishDTO dto,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        log.info("管理员 {} 发布公告: {}", loginUser.getUsername(), dto.getTitle());
        Long id = announcementService.publish(dto, loginUser.getTenantId(), loginUser.getUserId());
        return Result.success(id);
    }

    /**
     * 编辑公告
     */
    @PutMapping("/{id}")
    @Operation(summary = "编辑公告", description = "管理员编辑公告")
    public Result<Void> update(@PathVariable Long id,
                                @Valid @RequestBody AnnouncementPublishDTO dto,
                                @AuthenticationPrincipal LoginUser loginUser) {
        log.info("管理员 {} 编辑公告: id={}", loginUser.getUsername(), id);
        announcementService.update(id, dto);
        return Result.success();
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除公告", description = "管理员删除公告")
    public Result<Void> delete(@PathVariable Long id,
                                @AuthenticationPrincipal LoginUser loginUser) {
        log.info("管理员 {} 删除公告: id={}", loginUser.getUsername(), id);
        announcementService.delete(id);
        return Result.success();
    }
}
