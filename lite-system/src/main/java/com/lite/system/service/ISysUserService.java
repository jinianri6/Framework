package com.lite.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysUser;

import java.util.List;

/**
 * 用户 Service 接口
 */
public interface ISysUserService {

    /** 分页查询用户列表（含部门名称） */
    IPage<SysUser> selectUserList(SysUser user, Page<SysUser> page);

    /** 根据用户名查询用户 */
    SysUser selectUserByUserName(String userName);

    /** 根据ID查询用户（含部门名称） */
    SysUser selectUserById(Long userId);

    /** 新增用户（含角色关联，密码 BCrypt 加密） */
    void insertUser(SysUser user);

    /** 修改用户（含角色关联） */
    void updateUser(SysUser user);

    /** 批量删除用户 */
    void deleteUserByIds(Long[] userIds);

    /** 重置密码 */
    void resetPwd(SysUser user);

    /** 修改用户状态 */
    void changeStatus(SysUser user);

    /** 校验用户名唯一 */
    boolean checkUserNameUnique(String userName);
}
