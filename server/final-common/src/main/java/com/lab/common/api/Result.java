package com.lab.common.api;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结构。
 * <p>
 * 两个后端（Spring Boot 版与原生 Servlet 版）都使用同一个 Result，
 * 这样前端只需一套 axios 拦截器即可处理全部接口。
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 200 成功，401 未登录，403 无权限，500 业务/系统异常 */
    private int code;

    private String message;

    private T data;

    private long timestamp = System.currentTimeMillis();

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> ok(String message, T data) {
        Result<T> r = ok(data);
        r.setMessage(message);
        return r;
    }

    public static <T> Result<T> fail(String message) {
        return fail(500, message);
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public boolean isSuccess() {
        return code == 200;
    }
}
