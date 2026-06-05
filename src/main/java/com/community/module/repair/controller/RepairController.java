package com.community.module.repair.controller;

import com.community.common.result.PageResult;
import com.community.common.result.Result;
import com.community.module.repair.dto.RepairEvaluateDTO;
import com.community.module.repair.dto.RepairQueryDTO;
import com.community.module.repair.dto.RepairSubmitDTO;
import com.community.module.repair.service.RepairService;
import com.community.module.repair.vo.RepairVO;
import com.community.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 报修控制器（居民端）
 *
 * @author community
 */
@Slf4j
@RestController
@RequestMapping("/api/repair")
@Tag(name = "报修管理", description = "报修工单相关接口")
public class RepairController {

    private final RepairService repairService;

    public RepairController(RepairService repairService) {
        this.repairService = repairService;
    }

    /**
     * 提交报修
     */
    @PostMapping("/submit")
    @Operation(summary = "提交报修", description = "居民提交报修工单")
    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    public Result<Long> submitRepair(@Valid @RequestBody RepairSubmitDTO dto,
                                     @AuthenticationPrincipal LoginUser loginUser) {
        log.info("用户 {} 提交报修: {}", loginUser.getUsername(), dto.getTitle());
        Long orderId = repairService.submitRepair(dto, loginUser.getUserId(), loginUser.getTenantId());
        return Result.success(orderId);
    }

    /**
     * 查询我的报修列表
     */
    @GetMapping("/my-list")
    @Operation(summary = "我的报修", description = "查询当前用户的报修列表")
    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    public Result<PageResult<RepairVO>> getMyOrders(RepairQueryDTO dto,
                                                     @AuthenticationPrincipal LoginUser loginUser) {
        PageResult<RepairVO> result = repairService.getMyOrders(
                loginUser.getUserId(), loginUser.getTenantId(), dto);
        return Result.success(result);
    }

    /**
     * 查询工单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "工单详情", description = "查询报修工单详情")
    public Result<RepairVO> getOrderDetail(@PathVariable Long id) {
        RepairVO vo = repairService.getOrderDetail(id);
        return Result.success(vo);
    }

    /**
     * 验收评价
     */
    @PostMapping("/{id}/evaluate")
    @Operation(summary = "验收评价", description = "居民对已完成工单进行评价")
    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    public Result<Void> evaluate(@PathVariable Long id,
                                 @Valid @RequestBody RepairEvaluateDTO dto,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        log.info("用户 {} 评价工单 {}: {}星", loginUser.getUsername(), id, dto.getRating());
        repairService.evaluate(id, dto, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 查询待接单列表
     */
    @GetMapping("/pending")
    @Operation(summary = "待接单列表", description = "物业人员查询待接单工单")
    @PreAuthorize("hasAnyRole('WORKER', 'ADMIN')")
    public Result<PageResult<RepairVO>> getPendingOrders(RepairQueryDTO dto,
                                                          @AuthenticationPrincipal LoginUser loginUser) {
        PageResult<RepairVO> result = repairService.getPendingOrders(loginUser.getTenantId(), dto);
        return Result.success(result);
    }

    /**
     * 接单
     */
    @PostMapping("/{id}/accept")
    @Operation(summary = "接单", description = "物业人员接单")
    @PreAuthorize("hasAnyRole('WORKER', 'ADMIN')")
    public Result<Void> acceptOrder(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        log.info("物业人员 {} 接单: orderId={}", loginUser.getUsername(), id);
        repairService.acceptOrder(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 更新维修状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新状态", description = "更新工单维修状态")
    @PreAuthorize("hasAnyRole('WORKER', 'ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @RequestParam Integer targetStatus,
                                     @AuthenticationPrincipal LoginUser loginUser) {
        log.info("更新工单状态: orderId={}, targetStatus={}", id, targetStatus);
        repairService.updateStatus(id, targetStatus, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 查询我的工单列表（物业）
     */
    @GetMapping("/worker-list")
    @Operation(summary = "我的工单", description = "物业人员查询自己的工单列表")
    @PreAuthorize("hasAnyRole('WORKER', 'ADMIN')")
    public Result<PageResult<RepairVO>> getWorkerOrders(RepairQueryDTO dto,
                                                        @AuthenticationPrincipal LoginUser loginUser) {
        PageResult<RepairVO> result = repairService.getWorkerOrders(
                loginUser.getUserId(), loginUser.getTenantId(), dto);
        return Result.success(result);
    }
}
