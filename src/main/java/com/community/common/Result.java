package com.community.common;

/**
 * 统一 JSON 返回体，格式与《接口清单》一致：
 * { "code": 0, "message": "success", "data": ... }
 *
 * code = 0 表示成功；非 0 为业务错误（400/401/403/404/409/500）。
 */
public class Result<T> {

    private int code;
    private String message;
    private T data;

    public Result() {
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<T>();
        result.code = 0;
        result.message = "success";
        result.data = data;
        return result;
    }

    public static Result<Void> success() {
        return Result.<Void>success(null);
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<T>();
        result.code = code;
        result.message = message;
        result.data = null;
        return result;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
