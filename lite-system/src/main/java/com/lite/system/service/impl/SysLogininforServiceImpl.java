package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysLogininfor;
import com.lite.system.mapper.SysLogininforMapper;
import com.lite.system.service.ISysLogininforService;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class SysLogininforServiceImpl implements ISysLogininforService {

    private final SysLogininforMapper logininforMapper;

    public SysLogininforServiceImpl(SysLogininforMapper logininforMapper) {
        this.logininforMapper = logininforMapper;
    }

    @Override
    public void insertLogininfor(SysLogininfor logininfor) {
        logininforMapper.insert(logininfor);
    }

    @Override
    public IPage<SysLogininfor> selectLogininforList(SysLogininfor logininfor, Page<SysLogininfor> page) {
        return logininforMapper.selectPage(page, new LambdaQueryWrapper<SysLogininfor>()
                .like(logininfor.getUserName() != null, SysLogininfor::getUserName, logininfor.getUserName())
                .eq(logininfor.getStatus() != null, SysLogininfor::getStatus, logininfor.getStatus())
                .like(logininfor.getIpaddr() != null, SysLogininfor::getIpaddr, logininfor.getIpaddr())
                .orderByDesc(SysLogininfor::getInfoId));
    }

    @Override
    public void deleteLogininforByIds(Long[] infoIds) {
        logininforMapper.deleteBatchIds(Arrays.asList(infoIds));
    }

    @Override
    public void cleanLogininfor() {
        logininforMapper.delete(new LambdaQueryWrapper<>());
    }
}
