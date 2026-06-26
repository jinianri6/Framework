package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lite.common.utils.TreeUtils;
import com.lite.system.domain.SysDept;
import com.lite.system.mapper.SysDeptMapper;
import com.lite.system.service.ISysDeptService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class SysDeptServiceImpl implements ISysDeptService {

    private final SysDeptMapper deptMapper;

    public SysDeptServiceImpl(SysDeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    @Override
    public List<SysDept> selectDeptList(SysDept dept) {
        return deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDelFlag, "0")
                .eq(dept.getStatus() != null, SysDept::getStatus, dept.getStatus())
                .like(dept.getDeptName() != null, SysDept::getDeptName, dept.getDeptName())
                .orderByAsc(SysDept::getParentId)
                .orderByAsc(SysDept::getOrderNum));
    }

    @Override
    public List<SysDept> buildDeptTree(List<SysDept> depts) {
        return TreeUtils.buildTree(depts,
                SysDept::getDeptId,
                SysDept::getParentId,
                SysDept::setChildren,
                0L,
                Comparator.comparingInt(SysDept::getOrderNum));
    }
}
