package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysOperLog;
import com.lite.system.mapper.SysOperLogMapper;
import com.lite.system.service.ISysOperLogService;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class SysOperLogServiceImpl implements ISysOperLogService {

    private final SysOperLogMapper operLogMapper;

    public SysOperLogServiceImpl(SysOperLogMapper operLogMapper) {
        this.operLogMapper = operLogMapper;
    }

    @Override
    public void insertOperlog(SysOperLog operLog) {
        operLogMapper.insert(operLog);
    }

    @Override
    public IPage<SysOperLog> selectOperLogList(SysOperLog operLog, Page<SysOperLog> page) {
        return operLogMapper.selectPage(page, new LambdaQueryWrapper<SysOperLog>()
                .like(operLog.getTitle() != null, SysOperLog::getTitle, operLog.getTitle())
                .eq(operLog.getBusinessType() != null, SysOperLog::getBusinessType, operLog.getBusinessType())
                .eq(operLog.getStatus() != null, SysOperLog::getStatus, operLog.getStatus())
                .like(operLog.getOperName() != null, SysOperLog::getOperName, operLog.getOperName())
                .orderByDesc(SysOperLog::getOperId));
    }

    @Override
    public void deleteOperLogByIds(Long[] operIds) {
        operLogMapper.deleteBatchIds(Arrays.asList(operIds));
    }

    @Override
    public void cleanOperLog() {
        operLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
