package com.example.cartest.vo;

import lombok.Data;

/**
 * 全局统一返回结果
 */
@Data
public class ResultVO<T> {
    // 响应码：200成功，500失败，400参数错误
    private Integer code;
    // 响应提示语
    private String msg;
    // 响应数据
    private T data;

    // 成功返回（带提示+数据）
    public static <T> ResultVO<T> success(String msg, T data) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    // 成功返回（仅提示）
    public static <T> ResultVO<T> success(String msg) {
        return success(msg, null);
    }

    // 失败返回
    public static <T> ResultVO<T> fail(String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(500);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    // 参数错误返回
    public static <T> ResultVO<T> badRequest(String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(400);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    // 未授权返回（新增）
    public static <T> ResultVO<T> unauthorized(String msg) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(401);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}