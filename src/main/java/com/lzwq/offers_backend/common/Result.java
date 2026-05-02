package com.lzwq.offers_backend.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code; // 响应码，200表示成功，其他表示失败
    private String message; // 响应消息
    private T data; // 响应数据
    
    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    
    // 成功响应
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }
    
    // 成功响应（无数据）
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }
    
    // 失败响应
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }
    
    // 失败响应（指定错误码）
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
