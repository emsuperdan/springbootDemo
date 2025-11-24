package com.example.demo.common;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    NO_LOGIN(401, "未登录"),
    PERMISSION_DENIED(403, "无权限"),
    RESOURCE_NOT_FOUND(404, "资源不存在"),
    BUSINESS_ERROR(500, "业务错误"),
    SYSTEM_ERROR(501, "系统错误");


    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
