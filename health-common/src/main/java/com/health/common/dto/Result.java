package com.health.common.dto;


/**
 * 统一响应结果
 */

public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    private Result() {}

    public static Result<Void> ok() {
        Result<Void> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = null;
        return r;
    }

    /**
     * 返回纯消息(无数据)
     */
    public static Result<Void> okMsg(String message) {
        Result<Void> r = new Result<>();
        r.code = 200;
        r.message = message;
        r.data = null;
        return r;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> ok(String message, T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = message;
        r.data = data;
        return r;
    }

    public static <T> Result<T> fail() {
        return fail(500, "服务器内部错误");
    }

    public static <T> Result<T> fail(String message) {
        return fail(500, message);
    }

    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        r.data = null;
        return r;
    }

    public static <T> Result<T> unauthorized() {
        return fail(401, "未登录或登录已过期");
    }

    public static <T> Result<T> forbidden() {
        return fail(403, "无权限访问");
    }
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
