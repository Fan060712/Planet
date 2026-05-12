package com.planetlive.common.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMessage(ResultCode.SUCCESS.getMessage());
        r.setData(data);
        return r;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMessage(message);
        r.setData(data);
        return r;
    }

    public static <T> Result<T> failed(String message) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.FAILED.getCode());
        r.setMessage(message);
        return r;
    }

    public static <T> Result<T> validateFailed(String message) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.VALIDATE_FAILED.getCode());
        r.setMessage(message);
        return r;
    }

    public static <T> Result<T> unauthorized(String message) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.UNAUTHORIZED.getCode());
        r.setMessage(message);
        return r;
    }
}
