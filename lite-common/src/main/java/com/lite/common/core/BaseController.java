package com.lite.common.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.common.utils.ServletUtils;

/**
 * Controller 基类 —— 提供分页参数处理、统一响应快捷方法
 */
public class BaseController {

    /** 默认页码 */
    private static final int DEFAULT_PAGE_NUM = 1;
    /** 默认每页条数 */
    private static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 从请求参数获取 pageNum / pageSize，构建 MyBatis-Plus Page 对象。
     * 由子类 Controller 传给 Service，Service 调用 mapper.selectPage(page, wrapper)。
     */
    protected <T> Page<T> startPage() {
        Integer pageNum = ServletUtils.getParameterToInt("pageNum", DEFAULT_PAGE_NUM);
        Integer pageSize = ServletUtils.getParameterToInt("pageSize", DEFAULT_PAGE_SIZE);
        return new Page<>(pageNum, pageSize);
    }

    /**
     * 从 IPage 构建分页响应，直接提取 records 和 total
     */
    protected <T> TableDataInfo<T> getDataTable(IPage<T> page) {
        return TableDataInfo.success(page.getRecords(), page.getTotal());
    }

    /**
     * 根据影响行数返回操作结果
     */
    protected R<Void> toAjax(int rows) {
        return rows > 0 ? R.ok() : R.fail();
    }

    /**
     * 根据 boolean 返回操作结果
     */
    protected R<Void> toAjax(boolean result) {
        return result ? R.ok() : R.fail();
    }

    /** 快捷成功响应 */
    protected <T> R<T> success() { return R.ok(); }
    protected <T> R<T> success(T data) { return R.ok(data); }
    protected <T> R<T> success(String msg, T data) { return R.ok(msg, data); }

    /** 快捷失败响应 */
    protected <T> R<T> error() { return R.fail(); }
    protected <T> R<T> error(String msg) { return R.fail(msg); }
    protected <T> R<T> error(int code, String msg) { return R.fail(code, msg); }
}
