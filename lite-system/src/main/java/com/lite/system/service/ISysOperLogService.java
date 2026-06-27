package com.lite.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysOperLog;

/**
 * 操作日志 Service 接口
 */
public interface ISysOperLogService {

    /** 新增操作日志 */
    void insertOperlog(SysOperLog operLog);

    /** 分页查询 */
    IPage<SysOperLog> selectOperLogList(SysOperLog operLog, Page<SysOperLog> page);

    /** 批量删除 */
    void deleteOperLogByIds(Long[] operIds);

    /** 清空所有日志 */
    void cleanOperLog();
}
