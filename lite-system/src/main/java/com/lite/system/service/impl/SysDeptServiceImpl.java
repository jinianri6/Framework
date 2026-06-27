package com.lite.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lite.common.exception.ServiceException;
import com.lite.common.utils.TreeUtils;
import com.lite.system.domain.*;
import com.lite.system.mapper.SysDeptMapper;
import com.lite.system.mapper.SysUserMapper;
import com.lite.system.service.ISysDeptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class SysDeptServiceImpl implements ISysDeptService {

    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    public SysDeptServiceImpl(SysDeptMapper deptMapper, SysUserMapper userMapper) {
        this.deptMapper = deptMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<SysDept> selectDeptList(SysDept dept) {
        return deptMapper.selectDeptList(dept);
    }

    @Override
    public SysDept selectDeptById(Long deptId) {
        return deptMapper.selectById(deptId);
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

    @Override
    public boolean checkDeptNameUnique(SysDept dept) {
        Long count = deptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDeptName, dept.getDeptName())
                .eq(SysDept::getParentId, dept.getParentId())
                .eq(SysDept::getDelFlag, "0")
                .ne(dept.getDeptId() != null, SysDept::getDeptId, dept.getDeptId()));
        return count == 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertDept(SysDept dept) {
        if (!checkDeptNameUnique(dept)) {
            throw new ServiceException("同级下部门名称已存在");
        }
        // 构建 ancestors
        buildAncestors(dept);
        dept.setCreateBy("admin");
        deptMapper.insert(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(SysDept dept) {
        if (dept.getDeptId().equals(dept.getParentId())) {
            throw new ServiceException("上级部门不能选择自己");
        }
        if (!checkDeptNameUnique(dept)) {
            throw new ServiceException("同级下部门名称已存在");
        }
        // 重新构建 ancestors
        buildAncestors(dept);
        dept.setUpdateBy("admin");
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDeptById(Long deptId) {
        // 校验是否存在子部门
        Long childCount = deptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, deptId)
                .eq(SysDept::getDelFlag, "0"));
        if (childCount > 0) {
            throw new ServiceException("存在子部门，不允许删除");
        }
        // 校验是否存在关联用户
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, deptId)
                .eq(SysUser::getDelFlag, "0"));
        if (userCount > 0) {
            throw new ServiceException("部门存在用户，不允许删除");
        }
        deptMapper.deleteById(deptId);
    }

    /**
     * 根据 parentId 构建祖级列表：父 ancestors + 父 ID
     */
    private void buildAncestors(SysDept dept) {
        if (dept.getParentId() == null || dept.getParentId() == 0L) {
            dept.setAncestors("0");
        } else {
            SysDept parent = deptMapper.selectById(dept.getParentId());
            if (parent == null) {
                throw new ServiceException("父部门不存在");
            }
            dept.setAncestors(parent.getAncestors() + "," + parent.getDeptId());
        }
    }
}
