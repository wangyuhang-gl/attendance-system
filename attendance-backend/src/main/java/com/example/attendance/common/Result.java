package com.example.attendance.common;

import lombok.Data;

/** 统一响应体：{ code, message, data } */
@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public static <T> Result<T> ok() { return build(200, "success", null); }
    public static <T> Result<T> ok(T data) { return build(200, "success", data); }
    public static <T> Result<T> ok(String msg, T data) { return build(200, msg, data); }
    public static <T> Result<T> fail(String msg) { return build(400, msg, null); }
    public static <T> Result<T> fail(int code, String msg) { return build(code, msg, null); }

    private static <T> Result<T> build(int code, String message, T data) {
        Result<T> r = new Result<>();
        r.code = code; r.message = message; r.data = data;
        return r;
    }
}
