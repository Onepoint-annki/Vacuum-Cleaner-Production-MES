package com.shiyou.mes.common;

import java.util.HashMap;

public class ResultData extends HashMap<String, Object> {
    private int code;
    private String msg;
    private Object data;

    public ResultData(ResultCode resultCode, Object data) {
        this.code = resultCode.getCode();
        this.msg = resultCode.getMessage();
        this.data = data;

        put("code", code);
        put("msg", msg);
        put("data", data);
    }

    public ResultData(ResultCode resultCode) {
        this(resultCode, null);
    }

    public static ResultData success(Object data) {
        return new ResultData(ResultCode.SUCCESS, data);
    }

    public static ResultData success() {
        return success(null);
    }

    public static ResultData fail(ResultCode resultCode, Object data) {
        return new ResultData(resultCode, data);
    }

    public static ResultData fail(ResultCode resultCode) {
        return new ResultData(resultCode);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
        put("code", code);
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
        put("msg", msg);
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
        put("data", data);
    }
}
