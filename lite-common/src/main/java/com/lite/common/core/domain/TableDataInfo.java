package com.lite.common.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页列表响应体 —— 强类型泛型类
 *
 * @param <T> 列表元素类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableDataInfo<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;
    /** 提示信息 */
    private String msg;
    /** 总记录数 */
    private long total;
    /** 列表数据 */
    private List<T> rows;

    /**
     * 构建分页响应
     *
     * @param rows  当前页数据列表
     * @param total 总记录数
     */
    public static <T> TableDataInfo<T> success(List<T> rows, long total) {
        return new TableDataInfo<>(R.SUCCESS, "查询成功", total, rows);
    }
}
