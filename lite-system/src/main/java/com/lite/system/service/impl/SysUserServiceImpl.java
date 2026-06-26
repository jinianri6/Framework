package com.lite.system.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.common.exception.ServiceException;
import com.lite.system.domain.*;
import com.lite.system.mapper.*;
import com.lite.system.service.ISysUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SysUserServiceImpl implements ISysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    public SysUserServiceImpl(SysUserMapper userMapper,
                              SysUserRoleMapper userRoleMapper,
                              SysRoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public IPage<SysUser> selectUserList(SysUser user, Page<SysUser> page) {
        return userMapper.selectUserList(page, user);
    }

    @Override
    public SysUser selectUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    @Override
    public SysUser selectUserById(Long userId) {
        return userMapper.selectUserWithRolesById(userId);
    }

    @Override
    public boolean checkUserNameUnique(String userName) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserName, userName)
                .eq(SysUser::getDelFlag, "0"));
        return count == 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertUser(SysUser user) {
        if (!checkUserNameUnique(user.getUserName())) {
            throw new ServiceException("用户名已存在");
        }
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        userMapper.insert(user);
        insertUserRole(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUser user) {
        if (user.getUserId() == 1L) {
            throw new ServiceException("不允许操作超级管理员");
        }
        // 密码不在这里处理，单独的 resetPwd
        user.setPassword(null);
        userMapper.updateById(user);
        // 先删旧关联，再插新关联
        userRoleMapper.deleteByUserId(user.getUserId());
        insertUserRole(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserByIds(Long[] userIds) {
        for (Long userId : userIds) {
            if (userId == 1L) {
                throw new ServiceException("不允许操作超级管理员");
            }
        }
        userMapper.deleteBatchIds(Arrays.asList(userIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPwd(SysUser user) {
        if (user.getUserId() == 1L) {
            throw new ServiceException("不允许通过此接口重置超级管理员密码");
        }
        SysUser updateUser = new SysUser();
        updateUser.setUserId(user.getUserId());
        updateUser.setPassword(BCrypt.hashpw(user.getPassword()));
        userMapper.updateById(updateUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(SysUser user) {
        if (user.getUserId() == 1L) {
            throw new ServiceException("不允许操作超级管理员");
        }
        userMapper.updateById(user);
    }

    /**
     * 批量插入用户角色关联
     */
    private void insertUserRole(SysUser user) {
        Long[] roleIds = user.getRoleIds();
        if (roleIds != null && roleIds.length > 0) {
            List<SysUserRole> list = new ArrayList<>();
            for (Long roleId : roleIds) {
                list.add(new SysUserRole(user.getUserId(), roleId));
            }
            userRoleMapper.batchUserRole(list);
        }
    }
}
