package com.community.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 *
 * @author community
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /** 成功 */
    SUCCESS(200, "操作成功"),

    /** 客户端错误 */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有操作权限"),
    NOT_FOUND(404, "请求的资源不存在"),

    /** 业务错误 */
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ACCOUNT_DISABLED(1004, "账号已被禁用"),
    PHONE_ALREADY_EXISTS(1005, "手机号已被注册"),

    /** 报修模块错误 */
    REPAIR_ORDER_NOT_FOUND(2001, "工单不存在"),
    REPAIR_ORDER_ALREADY_ACCEPTED(2002, "工单已被接单"),
    REPAIR_ORDER_STATUS_ERROR(2003, "工单状态不正确"),
    REPAIR_ORDER_LOCKED(2004, "工单正在被处理，请稍后重试"),

    /** 缴费模块错误 */
    BILL_NOT_FOUND(3001, "账单不存在"),
    BILL_ALREADY_PAID(3002, "账单已缴纳"),
    BILL_AMOUNT_ERROR(3003, "缴费金额不正确"),

    /** 公告模块错误 */
    ANNOUNCEMENT_NOT_FOUND(4001, "公告不存在"),
    ANNOUNCEMENT_ALREADY_PUBLISHED(4002, "公告已发布"),

    /** 系统错误 */
    ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用");

    /** 状态码 */
    private final Integer code;

    /** 提示信息 */
    private final String message;
}
