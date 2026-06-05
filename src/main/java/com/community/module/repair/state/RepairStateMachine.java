package com.community.module.repair.state;

import com.community.common.enums.RepairStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * 报修工单状态机
 * <p>
 * 定义状态流转规则：
 * 待接单 -> 已接单 -> 维修中 -> 待验收 -> 已完成 -> 已评价
 *
 * @author community
 */
public class RepairStateMachine {

    private RepairStateMachine() {
        // 私有构造函数
    }

    /**
     * 状态流转规则
     */
    @Getter
    @AllArgsConstructor
    public enum StateTransition {
        /** 接单：待接单 -> 已接单 */
        ACCEPT(RepairStatus.PENDING, RepairStatus.ACCEPTED, "接单"),

        /** 开始维修：已接单 -> 维修中 */
        START_REPAIR(RepairStatus.ACCEPTED, RepairStatus.REPAIRING, "开始维修"),

        /** 维修完成：维修中 -> 待验收 */
        COMPLETE_REPAIR(RepairStatus.REPAIRING, RepairStatus.PENDING_REVIEW, "维修完成"),

        /** 验收通过：待验收 -> 已完成 */
        CONFIRM(RepairStatus.PENDING_REVIEW, RepairStatus.COMPLETED, "验收通过"),

        /** 评价：已完成 -> 已评价 */
        EVALUATE(RepairStatus.COMPLETED, RepairStatus.EVALUATED, "评价");

        private final RepairStatus from;
        private final RepairStatus to;
        private final String description;
    }

    /**
     * 验证状态流转是否合法
     *
     * @param fromStatus 当前状态
     * @param toStatus   目标状态
     * @return 是否合法
     */
    public static boolean isValidTransition(Integer fromStatus, Integer toStatus) {
        RepairStatus from = RepairStatus.fromCode(fromStatus);
        RepairStatus to = RepairStatus.fromCode(toStatus);

        return Arrays.stream(StateTransition.values())
                .anyMatch(t -> t.getFrom() == from && t.getTo() == to);
    }

    /**
     * 获取状态流转描述
     *
     * @param fromStatus 当前状态
     * @param toStatus   目标状态
     * @return 流转描述
     */
    public static String getTransitionDesc(Integer fromStatus, Integer toStatus) {
        RepairStatus from = RepairStatus.fromCode(fromStatus);
        RepairStatus to = RepairStatus.fromCode(toStatus);

        return Arrays.stream(StateTransition.values())
                .filter(t -> t.getFrom() == from && t.getTo() == to)
                .map(StateTransition::getDescription)
                .findFirst()
                .orElse("未知操作");
    }

    /**
     * 获取当前状态可以流转到的下一状态列表
     *
     * @param currentStatus 当前状态
     * @return 可流转的状态列表
     */
    public static List<RepairStatus> getNextStatuses(Integer currentStatus) {
        RepairStatus current = RepairStatus.fromCode(currentStatus);

        return Arrays.stream(StateTransition.values())
                .filter(t -> t.getFrom() == current)
                .map(StateTransition::getTo)
                .toList();
    }
}
