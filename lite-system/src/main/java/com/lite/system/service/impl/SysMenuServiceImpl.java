package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lite.common.enums.ResultCode;
import com.lite.common.exception.ServiceException;
import com.lite.common.utils.TreeUtils;
import com.lite.system.domain.SysMenu;
import com.lite.system.domain.vo.RouterVO;
import com.lite.system.domain.vo.TreeSelectVO;
import com.lite.system.mapper.SysMenuMapper;
import com.lite.system.service.ISysMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl implements ISysMenuService {

    private final SysMenuMapper menuMapper;

    public SysMenuServiceImpl(SysMenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    @Override
    public List<SysMenu> selectMenuList(SysMenu menu) {
        return menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(menu.getMenuName() != null, SysMenu::getMenuName, menu.getMenuName())
                .eq(menu.getStatus() != null, SysMenu::getStatus, menu.getStatus())
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getOrderNum));
    }

    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        return TreeUtils.buildTree(menus,
                SysMenu::getMenuId,
                SysMenu::getParentId,
                SysMenu::setChildren,
                0L,
                Comparator.comparingInt(SysMenu::getOrderNum));
    }

    @Override
    public List<SysMenu> selectMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = menuMapper.selectMenuTreeByUserId(userId);
        return buildMenuTree(menus);
    }

    @Override
    public List<TreeSelectVO> buildMenuTreeSelect(List<SysMenu> menus) {
        List<SysMenu> menuTree = buildMenuTree(menus);
        return menuTree.stream().map(this::toTreeSelect).collect(Collectors.toList());
    }

    private TreeSelectVO toTreeSelect(SysMenu menu) {
        TreeSelectVO vo = new TreeSelectVO(menu.getMenuId(), menu.getMenuName());
        List<SysMenu> children = menu.getChildren();
        if (children != null && !children.isEmpty()) {
            vo.setChildren(children.stream().map(this::toTreeSelect).collect(Collectors.toList()));
        }
        return vo;
    }

    @Override
    public SysMenu getById(Long menuId) {
        return menuMapper.selectById(menuId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertMenu(SysMenu menu) {
        menuMapper.insert(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(SysMenu menu) {
        if (menu.getMenuId().equals(menu.getParentId())) {
            throw new ServiceException("上级菜单不能选择自己");
        }
        menuMapper.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenuById(Long menuId) {
        Long childCount = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, menuId));
        if (childCount > 0) {
            throw new ServiceException("存在子菜单，不允许删除");
        }
        menuMapper.deleteById(menuId);
    }

    @Override
    public List<RouterVO> buildRouters(List<SysMenu> menus) {
        List<RouterVO> routers = new ArrayList<>();
        for (SysMenu menu : menus) {
            RouterVO router = new RouterVO();
            String path = menu.getPath();
            if (path != null && !path.isEmpty()) {
                router.setName(path.substring(0, 1).toUpperCase() + path.substring(1));
            }
            router.setPath(path);
            router.setHidden("1".equals(menu.getVisible()));
            router.setComponent(menu.getComponent());

            RouterVO.MetaVO meta = new RouterVO.MetaVO();
            meta.setTitle(menu.getMenuName());
            meta.setIcon(menu.getIcon());
            meta.setNoCache("1".equals(menu.getIsCache()));
            router.setMeta(meta);

            List<SysMenu> children = menu.getChildren();
            if (children != null && !children.isEmpty()) {
                router.setRedirect("noRedirect");
                router.setChildren(buildRouters(children));
            }
            routers.add(router);
        }
        return routers;
    }
}
