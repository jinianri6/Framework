package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lite.system.domain.SysRoleMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联 Mapper
 */
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    /**
     * 批量插入角色菜单关联
     */
    int batchRoleMenu(@Param("list") List<SysRoleMenu> list);

    /**
     * 根据角色ID删除所有关联
     */
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据菜单ID删除所有关联
     */
    int deleteByMenuId(@Param("menuId") Long menuId);
}
