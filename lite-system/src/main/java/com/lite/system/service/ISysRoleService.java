package com.lite.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysRole;

import java.util.List;

/**
 * 角色 Service 接口
 */
public interface ISysRoleService {

    /** 分页查询角色列表 */
    IPage<SysRole> selectRoleList(SysRole role, Page<SysRole> page);

    /** 查询所有正常角色（用于用户分配角色弹窗） */
    List<SysRole> selectRoleAll();

    /** 查询角色已分配的菜单 ID 列表（用于分配权限回显） */
    List<Long> selectMenuIdsByRoleId(Long roleId);

    /** 分配角色菜单权限（仅更新菜单关联，不动角色本身） */
    void assignRoleMenu(Long roleId, Long[] menuIds);

    /** 根据用户ID查询角色列表 */
    List<SysRole> selectRolesByUserId(Long userId);

    /** 新增角色（含菜单关联） */
    void insertRole(SysRole role);

    /** 修改角色（含菜单关联） */
    void updateRole(SysRole role);

    /** 批量删除角色 */
    void deleteRoleByIds(Long[] roleIds);

    /** 修改角色状态 */
    void changeStatus(SysRole role);

    /** 根据ID查询角色 */
    SysRole getById(Long roleId);
}
