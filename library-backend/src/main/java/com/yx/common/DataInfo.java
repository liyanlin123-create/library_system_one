package com.yx.common;
/**
 * 全局返回
 */

import
        com.fasterxml.jackson.annotation.JsonInclude
        ;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataInfo<T> {
    private Integer code;
    private String msg;
    private Long count;
    private T data;
    public static <T> DataInfo<T> ok(T data)
    {
        return new DataInfo<>(0, "ok", null,
                data);
    }

    public static <T> DataInfo<T> ok(T data,
                                     long count) {
        return new DataInfo<>(0, "ok",
                count, data);
    }
    public static <T> DataInfo<T>
    fail(String msg) {
        return new DataInfo<>(-1, msg, null,
                null);
    }
}