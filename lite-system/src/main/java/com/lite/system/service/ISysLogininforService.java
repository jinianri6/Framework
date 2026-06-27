package com.lite.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysLogininfor;

/**
 * 登录日志 Service 接口
 */
public interface ISysLogininforService {

    /** 新增登录日志 */
    void insertLogininfor(SysLogininfor logininfor);

    /** 分页查询 */
    IPage<SysLogininfor> selectLogininforList(SysLogininfor logininfor, Page<SysLogininfor> page);

    /** 批量删除 */
    void deleteLogininforByIds(Long[] infoIds);

    /** 清空 */
    void cleanLogininfor();
}
