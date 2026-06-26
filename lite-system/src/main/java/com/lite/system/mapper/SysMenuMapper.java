package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lite.system.domain.SysMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询该用户拥有的菜单权限标识（后续阶段补充 XML）
     */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询菜单树（后续阶段补充 XML，用于动态路由生成）
     */
    List<SysMenu> selectMenuTreeByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询已分配的菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
