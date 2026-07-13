package com.shiyou.mes.common;

public enum ResultCode {
    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "请先登录"),
    FORBIDDEN(403, "当前账号无权限访问该功能"),
    NOT_FOUND(404, "数据不存在"),
    USER_AND_PASSWORD_ERROR(1001, "工号或密码错误"),
    TOKEN_ERROR(1002, "登录已失效，请重新登录"),
    BUSINESS_ERROR(1003, "业务处理失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
}
