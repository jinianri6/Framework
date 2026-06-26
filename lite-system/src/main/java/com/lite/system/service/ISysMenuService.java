package com.lite.system.service;

import com.lite.system.domain.SysMenu;
import com.lite.system.domain.vo.RouterVO;
import com.lite.system.domain.vo.TreeSelectVO;

import java.util.List;

/**
 * 菜单 Service 接口
 */
public interface ISysMenuService {

    /** 查询菜单列表（扁平结构） */
    List<SysMenu> selectMenuList(SysMenu menu);

    /** 构建菜单树 */
    List<SysMenu> buildMenuTree(List<SysMenu> menus);

    /** 根据用户ID查询菜单树（用于前端动态路由） */
    List<SysMenu> selectMenuTreeByUserId(Long userId);

    /** 构建菜单下拉树（用于角色分配权限） */
    List<TreeSelectVO> buildMenuTreeSelect(List<SysMenu> menus);

    /** 新增菜单 */
    void insertMenu(SysMenu menu);

    /** 修改菜单 */
    void updateMenu(SysMenu menu);

    /** 根据ID删除菜单 */
    void deleteMenuById(Long menuId);

    /** 根据ID查询菜单 */
    SysMenu getById(Long menuId);

    /** 构建前端路由格式的菜单树 */
    List<RouterVO> buildRouters(List<SysMenu> menus);
}
