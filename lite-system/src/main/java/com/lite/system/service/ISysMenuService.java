package com.lite.system.service;

import com.lite.system.domain.SysMenu;
import com.lite.system.domain.vo.RouterVO;

import java.util.List;

/**
 * 菜单 Service 接口
 */
public interface ISysMenuService {

    /**
     * 根据用户ID查询菜单树（用于前端动态路由）
     */
    List<SysMenu> selectMenuTreeByUserId(Long userId);

    /**
     * 构建前端路由格式的菜单树
     */
    List<RouterVO> buildRouters(List<SysMenu> menus);
}
