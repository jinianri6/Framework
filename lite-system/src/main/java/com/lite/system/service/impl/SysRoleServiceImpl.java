package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.common.enums.ResultCode;
import com.lite.common.exception.ServiceException;
import com.lite.system.domain.*;
import com.lite.system.mapper.*;
import com.lite.system.service.ISysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SysRoleServiceImpl implements ISysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysMenuMapper menuMapper;

    public SysRoleServiceImpl(SysRoleMapper roleMapper,
                              SysRoleMenuMapper roleMenuMapper,
                              SysUserRoleMapper userRoleMapper,
                              SysMenuMapper menuMapper) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
        this.menuMapper = menuMapper;
    }

    @Override
    public IPage<SysRole> selectRoleList(SysRole role, Page<SysRole> page) {
        return roleMapper.selectPage(page, new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getDelFlag, "0")
                .like(role.getRoleName() != null, SysRole::getRoleName, role.getRoleName())
                .like(role.getRoleKey() != null, SysRole::getRoleKey, role.getRoleKey())
                .eq(role.getStatus() != null, SysRole::getStatus, role.getStatus())
                .orderByAsc(SysRole::getRoleSort));
    }

    @Override
    public List<SysRole> selectRoleAll() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getDelFlag, "0")
                .eq(SysRole::getStatus, "0"));
    }

    @Override
    public List<Long> selectMenuIdsByRoleId(Long roleId) {
        return menuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoleMenu(Long roleId, Long[] menuIds) {
        if (roleId == null) {
            throw new ServiceException("角色ID不能为空");
        }
        // 先删旧关联，再插新关联
        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && menuIds.length > 0) {
            List<SysRoleMenu> list = new ArrayList<>();
            for (Long menuId : menuIds) {
                list.add(new SysRoleMenu(roleId, menuId));
            }
            roleMenuMapper.batchRoleMenu(list);
        }
    }

    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    @Override
    public SysRole getById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertRole(SysRole role) {
        role.setCreateBy("admin"); // TODO: 后续接入 SecurityUtils 替换
        roleMapper.insert(role);
        // 保存角色菜单关联
        insertRoleMenu(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role) {
        role.setUpdateBy("admin");
        roleMapper.updateById(role);
        // 先删旧关联，再插新关联
        roleMenuMapper.deleteByRoleId(role.getRoleId());
        insertRoleMenu(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            if (roleId == 1L) {
                throw new ServiceException("不允许操作超级管理员角色");
            }
            // 校验是否已分配给用户
            Long count = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getRoleId, roleId));
            if (count > 0) {
                SysRole role = roleMapper.selectById(roleId);
                throw new ServiceException(String.format("角色【%s】已分配给用户，不能删除", role != null ? role.getRoleName() : ""));
            }
        }
        roleMapper.deleteBatchIds(Arrays.asList(roleIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(SysRole role) {
        if (role.getRoleId() == 1L) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
        roleMapper.updateById(role);
    }

    /**
     * 批量插入角色菜单关联
     */
    private void insertRoleMenu(SysRole role) {
        Long[] menuIds = role.getMenuIds();
        if (menuIds != null && menuIds.length > 0) {
            List<SysRoleMenu> list = new ArrayList<>();
            for (Long menuId : menuIds) {
                list.add(new SysRoleMenu(role.getRoleId(), menuId));
            }
            roleMenuMapper.batchRoleMenu(list);
        }
    }
}
